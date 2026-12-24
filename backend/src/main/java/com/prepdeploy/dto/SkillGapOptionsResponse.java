package com.prepdeploy.dto;

import com.prepdeploy.integration.NamedReference;
import java.util.List;

/** Names for the associate and account pickers in the user interface. */
public record SkillGapOptionsResponse(
        List<NamedReference> associates,
        List<NamedReference> accounts) {
}
