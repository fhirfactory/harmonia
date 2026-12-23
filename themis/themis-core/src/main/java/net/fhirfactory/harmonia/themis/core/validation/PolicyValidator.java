/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.validation;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.policy.SecurityContext;
import net.fhirfactory.harmonia.model.core.security.policy.valuesets.AuthorisationProfileItemAdjudicationStrategy;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
/**
 * Validates complete policy-repository structure before signing, activation or adjudication. The configured
 * restricted Roles may exist in a repository but cannot be granted Echo retrieval scope; this keeps bootstrap
 * authority separate from operational retrieval authority. Validation also checks populated collections, key
 * identity, complete items, references, profile cycles, Role containment and supported R1/R2 semantics, returning
 * safe paths rather than policy payloads. A valid result is structural evidence only: it neither authorizes a
 * management operation nor publishes a repository revision.
 */
public final class PolicyValidator {
    private final Set<String> restrictedRoleIds;

    /**
     * Creates a validator without additional Role restrictions. This is appropriate for contexts that do not own
     * the deployment's restricted Bootstrap Role identity; Central configures that identity explicitly.
     */
    public PolicyValidator() {
        this(Set.of());
    }

    /**
     * Creates a validator that rejects Echo retrieval scopes assigned to any listed restricted Role. The restriction
     * is applied to the complete repository before it can be signed, activated or used for adjudication, preventing
     * a valid scope object from elevating a bootstrap-only Role into operational retrieval authority.
     *
     * @param restrictedRoleIds Role identifiers prohibited from owning retrieval scope
     * @throws NullPointerException if the set or any member is null
     */
    public PolicyValidator(Set<String> restrictedRoleIds) {
        this.restrictedRoleIds = Set.copyOf(Objects.requireNonNull(restrictedRoleIds, "restrictedRoleIds"));
    }

    /**
     * Runs every whole-repository check and returns a deterministic set of safe findings.
     *
     * @param content full candidate content to validate
     * @return validation result; only an empty issue list is valid, and issues contain safe repository paths rather
     * than policy payload data
     */
    public PolicyValidationResult validate(PolicyRepositoryContent content) {
        List<PolicyValidationIssue> issues = new ArrayList<>();
        if (content == null) {
            issues.add(issue(PolicyValidationIssue.Code.EMPTY_REPOSITORY, "repository"));
            return new PolicyValidationResult(issues);
        }
        if (content.policies().isEmpty() || content.profileItems().isEmpty()
                || content.profiles().isEmpty() || content.roles().isEmpty()) {
            issues.add(issue(PolicyValidationIssue.Code.EMPTY_REPOSITORY, "repository"));
        }
        checkKeys(content, issues);
        checkItems(content.profileItems(), issues);
        checkProfileReferences(content, issues);
        checkCycles(content.profiles(), issues);
        checkRoleReferences(content, issues);
        content.roleRetrievalScopes().keySet().forEach(roleId -> {
            if (!content.roles().containsKey(roleId) || restrictedRoleIds.contains(roleId)) {
                issues.add(issue(PolicyValidationIssue.Code.INVALID_RETRIEVAL_SCOPE,
                        "roleRetrievalScopes/" + roleId));
            }
        });
        return new PolicyValidationResult(issues);
    }

    private static void checkKeys(PolicyRepositoryContent content, List<PolicyValidationIssue> issues) {
        content.policies().forEach((key, policy) -> {
            if (!key.equals(policy.id())) {
                issues.add(issue(PolicyValidationIssue.Code.KEY_ID_MISMATCH, "policies/" + key));
            }
        });
        content.profileItems().forEach((key, item) -> {
            if (!key.equals(item.id())) {
                issues.add(issue(PolicyValidationIssue.Code.KEY_ID_MISMATCH, "profileItems/" + key));
            }
        });
        content.profiles().forEach((key, profile) -> {
            if (!key.equals(profile.id())) {
                issues.add(issue(PolicyValidationIssue.Code.KEY_ID_MISMATCH, "profiles/" + key));
            }
            if (profile instanceof Role) {
                issues.add(issue(PolicyValidationIssue.Code.ROLE_CONTAINMENT, "profiles/" + key));
            }
        });
        content.roles().forEach((key, role) -> {
            if (!key.equals(role.id())) {
                issues.add(issue(PolicyValidationIssue.Code.KEY_ID_MISMATCH, "roles/" + key));
            }
            if (content.profiles().containsKey(key)) {
                issues.add(issue(PolicyValidationIssue.Code.KEY_ID_MISMATCH, "roles/" + key));
            }
        });
    }

    private static void checkItems(Map<String, AuthorisationProfileItem> items,
                                   List<PolicyValidationIssue> issues) {
        items.forEach((id, item) -> {
            String path = "profileItems/" + id;
            if (item.securityConcerns().isEmpty() || item.grantedPrivileges().isEmpty()) {
                issues.add(issue(PolicyValidationIssue.Code.EMPTY_ITEM, path));
            }
            if (item.strategy() != AuthorisationProfileItemAdjudicationStrategy.ADDITIVE_PRIVILEGE_GRANTING) {
                issues.add(issue(PolicyValidationIssue.Code.UNSUPPORTED_STRATEGY, path));
            }
            for (SecurityContext context : allContexts(item)) {
                if (!context.hasSupportedR1R2Boundaries()) {
                    issues.add(issue(PolicyValidationIssue.Code.UNSUPPORTED_BOUNDARY, path));
                }
            }
        });
    }

    private static List<SecurityContext> allContexts(AuthorisationProfileItem item) {
        List<SecurityContext> contexts = new ArrayList<>(item.securityConcerns());
        contexts.addAll(item.grantedPrivileges());
        return contexts;
    }

    private static void checkProfileReferences(PolicyRepositoryContent content,
                                               List<PolicyValidationIssue> issues) {
        content.profiles().forEach((id, profile) -> checkReferences(id, profile, content, issues));
    }

    private static void checkReferences(String id, AuthorisationProfile profile,
                                        PolicyRepositoryContent content,
                                        List<PolicyValidationIssue> issues) {
        String base = "profiles/" + id;
        profile.authorisationProfileItemIds().forEach(itemId -> {
            if (!content.profileItems().containsKey(itemId)) {
                issues.add(issue(PolicyValidationIssue.Code.MISSING_REFERENCE, base + "/items"));
            }
        });
        profile.containedProfileIds().forEach(profileId -> {
            if (content.roles().containsKey(profileId)) {
                issues.add(issue(PolicyValidationIssue.Code.ROLE_CONTAINMENT, base + "/profiles"));
            } else if (!content.profiles().containsKey(profileId)) {
                issues.add(issue(PolicyValidationIssue.Code.MISSING_REFERENCE, base + "/profiles"));
            }
        });
    }

    /** Uses active-path and completed sets to detect recursion while avoiding repeat traversal of shared profiles. */
    private static void checkCycles(Map<String, AuthorisationProfile> profiles,
                                    List<PolicyValidationIssue> issues) {
        Set<String> complete = new HashSet<>();
        Set<String> active = new HashSet<>();
        for (String id : profiles.keySet()) {
            visit(id, profiles, complete, active, issues);
        }
    }

    /** A back-edge to an active profile is a cycle; completed nodes may be safely reused by another parent. */
    private static void visit(String id, Map<String, AuthorisationProfile> profiles,
                              Set<String> complete, Set<String> active,
                              List<PolicyValidationIssue> issues) {
        if (complete.contains(id)) {
            return;
        }
        if (!active.add(id)) {
            issues.add(issue(PolicyValidationIssue.Code.PROFILE_CYCLE, "profiles/" + id));
            return;
        }
        AuthorisationProfile profile = profiles.get(id);
        if (profile != null) {
            for (String child : profile.containedProfileIds()) {
                if (profiles.containsKey(child)) {
                    visit(child, profiles, complete, active, issues);
                }
            }
        }
        active.remove(id);
        complete.add(id);
    }

    private static void checkRoleReferences(PolicyRepositoryContent content,
                                            List<PolicyValidationIssue> issues) {
        for (Map.Entry<String, Role> entry : content.roles().entrySet()) {
            String id = entry.getKey();
            checkReferences(id, entry.getValue(), content, issues);
            if (entry.getValue().authorisationProfileItemIds().isEmpty()
                    && entry.getValue().containedProfileIds().isEmpty()) {
                issues.add(issue(PolicyValidationIssue.Code.EMPTY_ITEM, "roles/" + id));
            }
        }
    }

    private static PolicyValidationIssue issue(PolicyValidationIssue.Code code, String path) {
        return new PolicyValidationIssue(code, path);
    }
}