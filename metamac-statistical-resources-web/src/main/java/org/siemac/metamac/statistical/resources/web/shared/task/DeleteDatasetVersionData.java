package org.siemac.metamac.statistical.resources.web.shared.task;

import org.siemac.metamac.core.common.dto.InternationalStringDto;

import com.gwtplatform.dispatch.annotation.GenDispatch;
import com.gwtplatform.dispatch.annotation.In;

@GenDispatch(isSecure = false)
public class DeleteDatasetVersionData {

    @In(1)
    String                datasetVersionUrn;

    @In(2)
    String                statisticalOperationUrn;

    @In(3)
    InternationalStringDto justification;
}
