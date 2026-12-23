/*
 Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later
 */
package net.fhirfactory.harmonia.themis.core.composition;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.policy.Role;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/**
 * Resolves one selected Role's transitive ordinary-profile composition into ordered complete items. It
 * preserves first-seen authoring order and deduplicates repeated item references without merging policy
 * semantics; repository validation runs before traversal so missing references and cycles are not silently
 * accepted as a partial authority composition.
 */
public final class RoleCompositionResolver {
    private final PolicyValidator validator;

    /**
     * Creates a resolver using the same whole-repository validator required by the decision path.
     *
     * @param validator validator for graph references, cycles and policy structure
     * @throws NullPointerException if the validator is {@code null}
     */
    public RoleCompositionResolver(PolicyValidator validator) {
        this.validator = validator;
    }

    /**
     * Resolves the selected Role and its nested ordinary profiles into each unique complete policy item.
     * Invalid content or an unknown Role is rejected rather than returning an incomplete set.
     *
     * @param content complete repository snapshot to validate and traverse
     * @param roleId identifier of the one selected Role
     * @return immutable items in deterministic depth-first authoring order
     * @throws IllegalArgumentException if content is invalid or the Role is absent
     */
    public List<AuthorisationProfileItem> resolve(PolicyRepositoryContent content, String roleId) {
        PolicyValidationResult validation = validator.validate(content);
        if (!validation.valid()) {
            throw new IllegalArgumentException("cannot resolve invalid policy repository: "
                    + validation.issues().getFirst().code());
        }
        Role role = content.roles().get(roleId);
        if (role == null) {
            throw new IllegalArgumentException("selected Role is not in repository");
        }
        LinkedHashSet<String> itemIds = new LinkedHashSet<>();
        Set<String> visitedProfiles = new LinkedHashSet<>();
        collect(role, content, visitedProfiles, itemIds);
        List<AuthorisationProfileItem> result = new ArrayList<>(itemIds.size());
        for (String itemId : itemIds) {
            result.add(content.profileItems().get(itemId));
        }
        return List.copyOf(result);
    }

    private static void collect(AuthorisationProfile profile, PolicyRepositoryContent content,
                                Set<String> visitedProfiles, Set<String> itemIds) {
        if (!visitedProfiles.add(profile.id())) {
            return;
        }
        itemIds.addAll(profile.authorisationProfileItemIds());
        for (String childId : profile.containedProfileIds()) {
            AuthorisationProfile child = content.profiles().get(childId);
            if (child != null) {
                collect(child, content, visitedProfiles, itemIds);
            }
        }
    }
}