package org.siemac.metamac.statistical.resources.web.server.handlers.task;

import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.facade.serviceapi.StatisticalResourcesServiceFacade;
import org.siemac.metamac.statistical.resources.web.shared.task.DeleteDatasetVersionDataAction;
import org.siemac.metamac.statistical.resources.web.shared.task.DeleteDatasetVersionDataResult;
import org.siemac.metamac.web.common.server.ServiceContextHolder;
import org.siemac.metamac.web.common.server.handlers.SecurityActionHandler;
import org.siemac.metamac.web.common.server.utils.WebExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.gwtplatform.dispatch.shared.ActionException;

@Component
public class DeleteDatasetVersionDataActionHandler extends SecurityActionHandler<DeleteDatasetVersionDataAction, DeleteDatasetVersionDataResult> {

    @Autowired
    private StatisticalResourcesServiceFacade statisticalResourcesServiceFacade;

    public DeleteDatasetVersionDataActionHandler() {
        super(DeleteDatasetVersionDataAction.class);
    }

    @Override
    public DeleteDatasetVersionDataResult executeSecurityAction(DeleteDatasetVersionDataAction action) throws ActionException {
        try {
            statisticalResourcesServiceFacade.deleteDatasetVersionData(ServiceContextHolder.getCurrentServiceContext(), action.getDatasetVersionUrn(), action.getStatisticalOperationUrn(), action.getJustification());
            return new DeleteDatasetVersionDataResult();
        } catch (MetamacException e) {
            throw WebExceptionUtils.createMetamacWebException(e);
        }
    }
}
