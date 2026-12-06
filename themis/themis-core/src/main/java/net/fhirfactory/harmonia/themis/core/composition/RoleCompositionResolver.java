/* Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later */
package net.fhirfactory.harmonia.themis.core.composition;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfile;
import net.fhirfactory.harmonia.model.core.security.policy.AuthorisationProfileItem;
import net.fhirfactory.harmonia.model.core.security.repository.PolicyRepositoryContent;
import net.fhirfactory.harmonia.model.core.security.policy.Role;

import net.fhirfactory.harmonia.themis.core.validation.PolicyValidationResult;
import net.fhirfactory.harmonia.themis.core.validation.PolicyValidator;
/** Resolves one selected Role into complete items without flattening their semantics. */
public final class RoleCompositionResolver {
    private final PolicyValidator validator;

    public RoleCompositionResolver(PolicyValidator validator) {
        this.validator = validator;
    }

    /** Resolves a validated Role composition in stable authoring order. */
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