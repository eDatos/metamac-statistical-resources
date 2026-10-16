package org.siemac.metamac.statistical.resources.web.client.administration.presenter;

import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;
import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getMessages;

import org.siemac.metamac.core.common.dto.InternationalStringDto;
import org.siemac.metamac.statistical.resources.core.enume.audit.domain.AuditEventTypeEnum;
import org.siemac.metamac.statistical.resources.navigation.shared.NameTokens;
import org.siemac.metamac.statistical.resources.web.client.AdminGatekeeper;
import org.siemac.metamac.statistical.resources.web.client.administration.view.handlers.AdministrationUiHandlers;
import org.siemac.metamac.statistical.resources.web.client.constants.StatisticalResourceWebConstants;
import org.siemac.metamac.statistical.resources.web.client.enums.StatisticalResourcesToolStripButtonEnum;
import org.siemac.metamac.statistical.resources.web.client.enums.StatisticalResourcesToolStripLayoutEnum;
import org.siemac.metamac.statistical.resources.web.client.events.SelectMenuButtonEvent;
import org.siemac.metamac.statistical.resources.web.client.events.SelectMenuLayoutEvent;
import org.siemac.metamac.statistical.resources.web.client.presenter.MainPagePresenter;
import org.siemac.metamac.statistical.resources.web.client.utils.PlaceRequestUtils;
import org.siemac.metamac.statistical.resources.web.shared.administration.GetAuditEventsAction;
import org.siemac.metamac.statistical.resources.web.shared.administration.GetAuditEventsResult;
import org.siemac.metamac.statistical.resources.web.shared.task.DeleteDatasetVersionDataAction;
import org.siemac.metamac.statistical.resources.web.shared.task.DeleteDatasetVersionDataResult;
import org.siemac.metamac.web.common.client.events.SetTitleEvent;
import org.siemac.metamac.web.common.client.events.ShowMessageEvent;
import org.siemac.metamac.web.common.client.utils.WaitingAsyncCallbackHandlingError;

import com.google.inject.Inject;
import com.google.web.bindery.event.shared.EventBus;
import com.gwtplatform.dispatch.shared.DispatchAsync;
import com.gwtplatform.mvp.client.HasUiHandlers;
import com.gwtplatform.mvp.client.Presenter;
import com.gwtplatform.mvp.client.View;
import com.gwtplatform.mvp.client.annotations.NameToken;
import com.gwtplatform.mvp.client.annotations.ProxyCodeSplit;
import com.gwtplatform.mvp.client.annotations.TitleFunction;
import com.gwtplatform.mvp.client.annotations.UseGatekeeper;
import com.gwtplatform.mvp.client.proxy.Place;
import com.gwtplatform.mvp.client.proxy.PlaceManager;
import com.gwtplatform.mvp.client.proxy.PlaceRequest;
import com.gwtplatform.mvp.client.proxy.Proxy;
import com.gwtplatform.mvp.client.proxy.RevealContentEvent;

public class AdministrationPresenter extends Presenter<AdministrationPresenter.AdministrationView, AdministrationPresenter.AdministrationProxy> implements AdministrationUiHandlers {

    private final DispatchAsync dispatcher;
    private final PlaceManager  placeManager;

    @ProxyCodeSplit
    @NameToken(NameTokens.administrationPage)
    @UseGatekeeper(AdminGatekeeper.class)
    public interface AdministrationProxy extends Proxy<AdministrationPresenter>, Place {
    }

    public interface AdministrationView extends View, HasUiHandlers<AdministrationUiHandlers> {

        void setAuditEvents(GetAuditEventsResult result);
    }

    @Inject
    public AdministrationPresenter(EventBus eventBus, AdministrationView view, AdministrationProxy proxy, DispatchAsync dispatcher, PlaceManager placeManager) {
        super(eventBus, view, proxy);
        this.dispatcher = dispatcher;
        this.placeManager = placeManager;
        getView().setUiHandlers(this);
    }

    @TitleFunction
    public static String getTranslatedTitle() {
        return getConstants().breadcrumbAdministration();
    }

    @Override
    protected void revealInParent() {
        RevealContentEvent.fire(this, MainPagePresenter.TYPE_SetContextAreaContent, this);
    }

    @Override
    protected void onReset() {
        super.onReset();
        SetTitleEvent.fire(this, getConstants().administration());
        if (PlaceRequestUtils.isNameTokenInPlaceHierarchy(placeManager, NameTokens.operationPage)) {
            SelectMenuLayoutEvent.fire(this, StatisticalResourcesToolStripLayoutEnum.OPERATION_RESOURCES);
            SelectMenuButtonEvent.fire(this, StatisticalResourcesToolStripButtonEnum.ADMINISTRATION);
        } else {
            SelectMenuLayoutEvent.fire(this, StatisticalResourcesToolStripLayoutEnum.STATISTIC_DESKTOP);
        }
    }

    @Override
    public void prepareFromRequest(PlaceRequest request) {
        super.prepareFromRequest(request);
        retrieveAuditEvents(0, StatisticalResourceWebConstants.MAIN_LIST_MAX_RESULTS);
    }

    @Override
    public void retrieveAuditEvents(int firstResult, int maxResults) {
        dispatcher.execute(new GetAuditEventsAction(firstResult, maxResults, AuditEventTypeEnum.DATASET_VERSION_DATA_DELETED), new WaitingAsyncCallbackHandlingError<GetAuditEventsResult>(this) {

            @Override
            public void onWaitSuccess(GetAuditEventsResult result) {
                getView().setAuditEvents(result);
            }
        });
    }

    @Override
    public void deleteDatasetVersionData(String datasetVersionUrn, InternationalStringDto justification) {
        dispatcher.execute(new DeleteDatasetVersionDataAction(datasetVersionUrn, justification), new WaitingAsyncCallbackHandlingError<DeleteDatasetVersionDataResult>(this) {

            @Override
            public void onWaitSuccess(DeleteDatasetVersionDataResult result) {
                ShowMessageEvent.fireSuccessMessage(AdministrationPresenter.this, getMessages().deleteDatasetVersionDataSuccessful());
                retrieveAuditEvents(0, StatisticalResourceWebConstants.MAIN_LIST_MAX_RESULTS);
            }
        });
    }
}
