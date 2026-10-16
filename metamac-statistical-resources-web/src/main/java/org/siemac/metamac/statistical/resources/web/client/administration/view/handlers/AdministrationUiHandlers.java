package org.siemac.metamac.statistical.resources.web.client.administration.view.handlers;

import org.siemac.metamac.core.common.dto.InternationalStringDto;

import com.gwtplatform.mvp.client.UiHandlers;

public interface AdministrationUiHandlers extends UiHandlers {

    void deleteDatasetVersionData(String datasetVersionUrn, InternationalStringDto justification);

    void retrieveAuditEvents(int firstResult, int maxResults);
}
