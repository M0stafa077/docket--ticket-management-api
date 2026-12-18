package com.docket.docket.project.exceptions;

import com.docket.docket.common.exceptions.BusinessRuleException;

public class SlugRequiredException extends BusinessRuleException {

    public SlugRequiredException() {
        super("slug_required", "Cannot derive a slug from the name, send a slug");
    }
}
