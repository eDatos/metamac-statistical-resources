package org.siemac.metamac.statistical.resources.web.client.administration.view;

import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;

import org.siemac.metamac.core.common.dto.InternationalStringDto;
import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;
import org.siemac.metamac.statistical.resources.web.client.administration.model.ds.AuditEventDS;
import org.siemac.metamac.statistical.resources.web.client.administration.model.record.AuditEventRecord;
import org.siemac.metamac.statistical.resources.web.client.administration.presenter.AdministrationPresenter;
import org.siemac.metamac.statistical.resources.web.client.administration.view.handlers.AdministrationUiHandlers;
import org.siemac.metamac.statistical.resources.web.client.constants.StatisticalResourceWebConstants;
import org.siemac.metamac.statistical.resources.web.client.widgets.windows.DeleteDatasetVersionDataWindow;
import org.siemac.metamac.statistical.resources.web.shared.administration.GetAuditEventsResult;
import org.siemac.metamac.web.common.client.resources.GlobalResources;
import org.siemac.metamac.web.common.client.widgets.CustomToolStripButton;
import org.siemac.metamac.web.common.client.widgets.PaginatedListGrid;
import org.siemac.metamac.web.common.client.widgets.WarningWindow;
import org.siemac.metamac.web.common.client.widgets.actions.PaginatedAction;

import com.google.gwt.user.client.ui.Widget;
import com.google.inject.Inject;
import com.gwtplatform.mvp.client.ViewWithUiHandlers;
import com.smartgwt.client.types.Autofit;
import com.smartgwt.client.widgets.events.ClickEvent;
import com.smartgwt.client.widgets.events.ClickHandler;
import com.smartgwt.client.widgets.grid.ListGridField;
import com.smartgwt.client.widgets.layout.HLayout;
import com.smartgwt.client.widgets.layout.VLayout;
import com.smartgwt.client.widgets.tab.Tab;
import com.smartgwt.client.widgets.tab.TabSet;
import com.smartgwt.client.widgets.toolbar.ToolStrip;

public class AdministrationViewImpl extends ViewWithUiHandlers<AdministrationUiHandlers> implements AdministrationPresenter.AdministrationView {

    private VLayout                        panel;
    private PaginatedListGrid              auditList;

    private DeleteDatasetVersionDataWindow deleteDatasetVersionDataWindow;

    @Inject
    public AdministrationViewImpl() {
        super();

        createDeleteDatasetVersionDataWindow();

        CustomToolStripButton deleteDatasetVersionDataButton = new CustomToolStripButton(getConstants().deleteDatasetVersionData(), GlobalResources.RESOURCE.deleteListGrid().getURL());
        deleteDatasetVersionDataButton.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                deleteDatasetVersionDataWindow.show();
            }
        });

        ToolStrip toolStrip = new ToolStrip();
        toolStrip.setWidth100();
        toolStrip.addButton(deleteDatasetVersionDataButton);

        auditList = new PaginatedListGrid(StatisticalResourceWebConstants.MAIN_LIST_MAX_RESULTS, new PaginatedAction() {

            @Override
            public void retrieveResultSet(int firstResult, int maxResults) {
                getUiHandlers().retrieveAuditEvents(firstResult, maxResults);
            }
        });
        auditList.getListGrid().setAutoFitData(Autofit.VERTICAL);
        auditList.getListGrid().setAutoFitMaxRecords(StatisticalResourceWebConstants.MAIN_LIST_MAX_RESULTS);
        auditList.getListGrid().setDataSource(new AuditEventDS());
        auditList.getListGrid().setUseAllDataSourceFields(false);

        ListGridField fieldDate = new ListGridField(AuditEventDS.DATE, getConstants().auditEventDate());
        fieldDate.setWidth(160);
        ListGridField fieldUser = new ListGridField(AuditEventDS.USER, getConstants().auditEventUser());
        fieldUser.setWidth(200);
        ListGridField fieldUrn = new ListGridField(AuditEventDS.URN, getConstants().deleteDatasetVersionDataUrn());
        ListGridField fieldJustification = new ListGridField(AuditEventDS.JUSTIFICATION, getConstants().deleteDatasetVersionDataJustification());
        fieldJustification.setEscapeHTML(true);
        auditList.getListGrid().setFields(fieldDate, fieldUser, fieldUrn, fieldJustification);

        VLayout listPanel = new VLayout();
        listPanel.addMember(toolStrip);
        listPanel.addMember(auditList);

        HLayout tabPanel = new HLayout();
        tabPanel.setMargin(15);
        tabPanel.addMember(listPanel);

        Tab dataDeletionTab = new Tab(getConstants().administrationDataDeletionTab());
        dataDeletionTab.setPane(tabPanel);

        TabSet tabSet = new TabSet();
        tabSet.addTab(dataDeletionTab);

        panel = new VLayout();
        panel.setMargin(15);
        panel.addMember(tabSet);
    }

    private void createDeleteDatasetVersionDataWindow() {
        deleteDatasetVersionDataWindow = new DeleteDatasetVersionDataWindow(getConstants().deleteDatasetVersionData(), getConstants().deleteDatasetVersionDataOptionsMessage());
        deleteDatasetVersionDataWindow.setVisible(false);
        deleteDatasetVersionDataWindow.getDeleteButtonHandlers().addClickHandler(new com.smartgwt.client.widgets.form.fields.events.ClickHandler() {

            @Override
            public void onClick(com.smartgwt.client.widgets.form.fields.events.ClickEvent event) {
                if (deleteDatasetVersionDataWindow.validate()) {
                    final String datasetVersionUrn = deleteDatasetVersionDataWindow.getDatasetVersionUrn();
                    final InternationalStringDto justification = deleteDatasetVersionDataWindow.getJustification();

                    final WarningWindow warningWindow = new WarningWindow(getConstants().warning(), getConstants().deleteDatasetVersionDataWarning());
                    warningWindow.setCancelable(true);
                    warningWindow.getAcceptButton().addClickHandler(new ClickHandler() {

                        @Override
                        public void onClick(ClickEvent event) {
                            getUiHandlers().deleteDatasetVersionData(datasetVersionUrn, justification);
                            deleteDatasetVersionDataWindow.hide();
                        }
                    });
                }
            }
        });
    }

    @Override
    public void setAuditEvents(GetAuditEventsResult result) {
        AuditEventRecord[] records = new AuditEventRecord[result.getAuditEventDtos().size()];
        int index = 0;
        for (AuditEventDto dto : result.getAuditEventDtos()) {
            records[index++] = new AuditEventRecord(dto);
        }
        auditList.getListGrid().setData(records);
        auditList.refreshPaginationInfo(result.getFirstResultOut(), result.getAuditEventDtos().size(), result.getTotalResults());
    }

    @Override
    public Widget asWidget() {
        return panel;
    }
}
