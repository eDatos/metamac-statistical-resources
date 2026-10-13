package org.siemac.metamac.statistical.resources.web.shared.task;

import com.gwtplatform.dispatch.annotation.GenDispatch;
import com.gwtplatform.dispatch.annotation.In;

@GenDispatch(isSecure = false)
public class DeleteDatasetVersionData {

    @In(1)
    String datasetVersionUrn;
}
