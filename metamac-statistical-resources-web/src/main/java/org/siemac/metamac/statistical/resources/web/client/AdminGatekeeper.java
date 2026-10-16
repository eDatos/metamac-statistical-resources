package org.siemac.metamac.statistical.resources.web.client;

import org.siemac.metamac.sso.client.MetamacPrincipal;
import org.siemac.metamac.statistical.resources.core.constants.StatisticalResourcesConstants;
import org.siemac.metamac.statistical.resources.core.enume.domain.StatisticalResourcesRoleEnum;
import org.siemac.metamac.web.common.client.LoggedInGatekeeper;

import com.google.inject.Inject;
import com.google.web.bindery.event.shared.EventBus;

public class AdminGatekeeper extends LoggedInGatekeeper {

    private final StatisticalResourcesRoleEnum[] allowedRoles = new StatisticalResourcesRoleEnum[]{StatisticalResourcesRoleEnum.ADMINISTRADOR};

    @Inject
    public AdminGatekeeper(EventBus eventBus) {
        super(eventBus);
    }

    @SuppressWarnings("rawtypes")
    @Override
    public Enum[] getAllowedRoles() {
        return allowedRoles;
    }

    @Override
    public String getApplicationId() {
        return StatisticalResourcesConstants.APPLICATION_ID;
    }

    @Override
    public MetamacPrincipal getCurrentUser() {
        return StatisticalResourcesWeb.getCurrentUser();
    }
}
