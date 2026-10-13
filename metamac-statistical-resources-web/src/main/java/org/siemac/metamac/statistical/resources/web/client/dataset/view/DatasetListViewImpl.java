package org.siemac.metamac.statistical.resources.web.client.dataset.view;

import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;

import java.util.ArrayList;
import java.util.List;

import org.siemac.metamac.core.common.dto.ExternalItemDto;
import org.siemac.metamac.core.common.enume.domain.VersionTypeEnum;
import org.siemac.metamac.core.common.util.shared.UrnUtils;
import org.siemac.metamac.statistical.resources.core.dto.datasets.DatasetVersionBaseDto;
import org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesDefaults;
import org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb;
import org.siemac.metamac.statistical.resources.web.client.base.utils.SiemacMetadataExternalField;
import org.siemac.metamac.statistical.resources.web.client.base.view.StatisticalResourceUpdateMultipleResourcesListViewImpl;
import org.siemac.metamac.statistical.resources.web.client.base.widgets.NewStatisticalResourceWindow;
import org.siemac.metamac.statistical.resources.web.client.dataset.model.ds.DatasetDS;
import org.siemac.metamac.statistical.resources.web.client.dataset.model.record.DatasetRecord;
import org.siemac.metamac.statistical.resources.web.client.dataset.presenter.DatasetListPresenter;
import org.siemac.metamac.statistical.resources.web.client.dataset.utils.DatasetClientSecurityUtils;
import org.siemac.metamac.statistical.resources.web.client.dataset.utils.DatasetMetadataExternalField;
import org.siemac.metamac.statistical.resources.web.client.dataset.view.handlers.DatasetListUiHandlers;
import org.siemac.metamac.statistical.resources.web.client.dataset.widgets.DatasetVersionSearchSectionStack;
import org.siemac.metamac.statistical.resources.web.client.dataset.widgets.ImportZipDatasourceWithMappingWindow;
import org.siemac.metamac.statistical.resources.web.client.dataset.widgets.NewDatasetWindow;
import org.siemac.metamac.statistical.resources.web.client.utils.CommonUtils;
import org.siemac.metamac.statistical.resources.web.client.utils.PlaceRequestUtils;
import org.siemac.metamac.statistical.resources.web.client.utils.ResourceFieldUtils;
import org.siemac.metamac.statistical.resources.web.client.utils.StatisticalResourcesRecordUtils;
import org.siemac.metamac.statistical.resources.web.client.widgets.windows.DeleteDatasetVersionDataWindow;
import org.siemac.metamac.statistical.resources.web.client.widgets.windows.ValidationRejectionWindow;
import org.siemac.metamac.statistical.resources.web.shared.criteria.DatasetVersionWebCriteria;
import org.siemac.metamac.statistical.resources.web.shared.dataset.GetDatasetVersionsResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetDataProviderPaginatedListResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetDataProviderSchemesPaginatedListResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetDsdsPaginatedListResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetDsdsWithoutVersionPaginatedListResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetGeographicalGranularitiesListResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetStatisticalOperationsPaginatedListResult;
import org.siemac.metamac.statistical.resources.web.shared.external.GetTemporalGranularitiesListResult;
import org.siemac.metamac.web.common.client.widgets.BaseAdvancedSearchSectionStack;
import org.siemac.metamac.web.common.client.widgets.CustomToolStripButton;
import org.siemac.metamac.web.common.client.widgets.WarningWindow;

import com.google.gwt.user.client.ui.Widget;
import com.google.inject.Inject;
import com.smartgwt.client.widgets.events.ClickEvent;
import com.smartgwt.client.widgets.events.ClickHandler;
import com.smartgwt.client.widgets.grid.ListGridRecord;
import com.smartgwt.client.widgets.grid.events.RecordClickEvent;
import com.smartgwt.client.widgets.grid.events.RecordClickHandler;

public class DatasetListViewImpl extends StatisticalResourceUpdateMultipleResourcesListViewImpl<DatasetListUiHandlers> implements DatasetListPresenter.DatasetListView {

    private DatasetVersionSearchSectionStack     searchSectionStack;

    private CustomToolStripButton                importDatasourcesButton;
    private CustomToolStripButton                deleteDatasetVersionDataButton;

    private ImportZipDatasourceWithMappingWindow importZipDatasourceWithMappingWindow;
    private NewDatasetWindow                     newDatasetWindow;
    private DeleteDatasetVersionDataWindow       deleteDatasetVersionDataWindow;

    @Inject
    public DatasetListViewImpl() {
        super();

        // ToolStrip
        importDatasourcesButton = createImportDatasourcesButton();
        toolStrip.addButton(importDatasourcesButton);

        // Administration: delete the data (not the metadata) of a dataset version
        createDeleteDatasetVersionDataWindow();
        deleteDatasetVersionDataButton = createDeleteDatasetVersionDataButton();
        toolStrip.addButton(deleteDatasetVersionDataButton);

        // ListGrid

        listGrid.getListGrid().setDataSource(new DatasetDS());
        listGrid.getListGrid().addRecordClickHandler(new RecordClickHandler() {

            @Override
            public void onRecordClick(RecordClickEvent event) {
                if (event.getFieldNum() != 0) { // Clicking checkBox will be ignored
                    String urn = ((DatasetRecord) event.getRecord()).getAttribute(DatasetDS.URN);
                    getUiHandlers().goToDataset(urn);
                }
            }
        });
        listGrid.getListGrid().setFields(ResourceFieldUtils.getDatasetListGridFields());

        // Delete configuration window

        deleteConfirmationWindow.getYesButton().addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                getUiHandlers().deleteDatasets(getSelectedResourcesUrns());
            }
        });

        // Import datasources window

        createUploadForm();
    }

    @Override
    public void setUiHandlers(DatasetListUiHandlers uiHandlers) {
        super.setUiHandlers(uiHandlers);
        searchSectionStack.setUiHandlers(uiHandlers);
        if (importZipDatasourceWithMappingWindow != null) {
            importZipDatasourceWithMappingWindow.setUiHandlers(uiHandlers);
        }
    }

    @Override
    public void setDatasetPaginatedList(GetDatasetVersionsResult result) {
        setDatasetList(result.getDatasetVersionBaseDtos());
        listGrid.refreshPaginationInfo(result.getFirstResultOut(), result.getDatasetVersionBaseDtos().size(), result.getTotalResults());
    }

    @Override
    public void clearSearchSection() {
        searchSectionStack.clearSearchSection();
        resetVisibilityButtonsByOperation();
    }

    private CustomToolStripButton createDeleteDatasetVersionDataButton() {
        CustomToolStripButton button = new CustomToolStripButton(getConstants().deleteDatasetVersionData(),
                org.siemac.metamac.web.common.client.resources.GlobalResources.RESOURCE.deleteListGrid().getURL());
        button.setVisible(DatasetClientSecurityUtils.canDeleteDatasetVersionData());
        button.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                deleteDatasetVersionDataWindow.show();
            }
        });
        return button;
    }

    private void createDeleteDatasetVersionDataWindow() {
        deleteDatasetVersionDataWindow = new DeleteDatasetVersionDataWindow(getConstants().deleteDatasetVersionData(), getConstants().deleteDatasetVersionDataOptionsMessage());
        deleteDatasetVersionDataWindow.setVisible(false);
        deleteDatasetVersionDataWindow.getDeleteButtonHandlers().addClickHandler(new com.smartgwt.client.widgets.form.fields.events.ClickHandler() {

            @Override
            public void onClick(com.smartgwt.client.widgets.form.fields.events.ClickEvent event) {
                if (deleteDatasetVersionDataWindow.validate()) {
                    final String datasetVersionUrn = deleteDatasetVersionDataWindow.getDatasetVersionUrn();

                    final WarningWindow warningWindow = new WarningWindow(getConstants().warning(), getConstants().deleteDatasetVersionDataWarning());
                    warningWindow.setCancelable(true);
                    warningWindow.getAcceptButton().addClickHandler(new ClickHandler() {

                        @Override
                        public void onClick(ClickEvent event) {
                            getUiHandlers().deleteDatasetVersionData(datasetVersionUrn);
                            deleteDatasetVersionDataWindow.hide();
                        }
                    });
                }
            }
        });
    }

    private void resetVisibilityButtonsByOperation() {
        importDatasourcesButton.setVisible(DatasetClientSecurityUtils.canImportDatasourcesInStatisticalOperation());
        deleteDatasetVersionDataButton.setVisible(DatasetClientSecurityUtils.canDeleteDatasetVersionData());
        if (this.newButton != null) {
            this.newButton.setVisible(canCreate());
        }
    }

    @Override
    public void createUploadForm() {
        // Import datasources window

        importZipDatasourceWithMappingWindow = new ImportZipDatasourceWithMappingWindow() {

            @Override
            protected void uploadSuccess(String message) {
                getUiHandlers().datasourcesImportationSucceed(message);
            }

            @Override
            protected void uploadFailed(String error) {
                getUiHandlers().datasourcesImportationFailed(error);
            }
        };

        importZipDatasourceWithMappingWindow.setUiHandlers(getUiHandlers());
    }

    @Override
    public void setDsdsForRelatedDsd(GetDsdsPaginatedListResult result) {
        List<ExternalItemDto> externalItemsDtos = result.getDsdsList();
        newDatasetWindow.setExternalItemsForRelatedDsd(externalItemsDtos, result.getFirstResultOut(), externalItemsDtos.size(), result.getTotalResults());
    }

    @Override
    public void setStatisticalOperationsForDsdSelection(List<ExternalItemDto> results, ExternalItemDto defaultSelected) {
        newDatasetWindow.setStatisticalOperationsForRelatedDsd(results, defaultSelected);
    }

    private void setDatasetList(List<DatasetVersionBaseDto> datasetVersionBaseDtos) {
        DatasetRecord[] records = StatisticalResourcesRecordUtils.getDatasetRecords(datasetVersionBaseDtos);
        listGrid.getListGrid().setData(records);
    }

    @Override
    public Widget asWidget() {
        return panel;
    }

    @Override
    protected NewStatisticalResourceWindow getNewStatisticalResourceWindow() {
        return newDatasetWindow;
    }

    //
    // LISTGRID
    //

    @Override
    protected void retrieveResultSet(int firstResult, int maxResults) {
        getUiHandlers().retrieveDatasets(firstResult, maxResults, getDatasetVersionWebCriteria());
    }

    //
    // LISTGRID BUTTONS
    //

    // Create

    @Override
    protected ClickHandler getNewButtonClickHandler() {
        return new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                if (StatisticalResourcesDefaults.defaultLanguage == null) {
                    getUiHandlers().createNewDatasetFailed(StatisticalResourcesWeb.getMessages().defaultLanguageIsNull());
                    return;
                }
                newDatasetWindow = new NewDatasetWindow(getConstants().datasetCreate());
                newDatasetWindow.setUiHandlers(getUiHandlers());
                newDatasetWindow.getSave().addClickHandler(new com.smartgwt.client.widgets.form.fields.events.ClickHandler() {

                    @Override
                    public void onClick(com.smartgwt.client.widgets.form.fields.events.ClickEvent event) {
                        if (newDatasetWindow.validateForm()) {
                            getUiHandlers().createDataset(newDatasetWindow.getNewDatasetVersionDto());
                            newDatasetWindow.destroy();
                        }
                    }
                });
                newDatasetWindow.setDefaultLanguage(StatisticalResourcesDefaults.defaultLanguage);
                newDatasetWindow.setDefaultMaintainer(StatisticalResourcesDefaults.defaultAgency);
            }
        };
    }

    // Sent to production validation

    @Override
    protected ClickHandler getSendToProductionValidationClickHandler() {
        return new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                List<DatasetVersionBaseDto> datasetVersionDtos = StatisticalResourcesRecordUtils.getDatasetVersionBaseDtosFromListGridRecords(listGrid.getListGrid().getSelectedRecords());
                getUiHandlers().sendToProductionValidation(datasetVersionDtos);
            }
        };
    }

    // Send to diffusion validation

    @Override
    protected ClickHandler getSendToDiffusionValidationClickHandler() {
        return new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                List<DatasetVersionBaseDto> datasetVersionDtos = StatisticalResourcesRecordUtils.getDatasetVersionBaseDtosFromListGridRecords(listGrid.getListGrid().getSelectedRecords());
                getUiHandlers().sendToDiffusionValidation(datasetVersionDtos);
            }
        };
    }

    // Reject validation

    @Override
    protected ClickHandler getUpdateDatasetsInGroupValidationClickHandler() {
        return new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                List<DatasetVersionBaseDto> datasetVersionDtos = StatisticalResourcesRecordUtils.getDatasetVersionBaseDtosFromListGridRecords(listGrid.getListGrid().getSelectedRecords());
                if (!datasetVersionDtos.isEmpty()) {
                    if (datasetVersionDtos.size() <= CommonUtils.getMaxNumberOfUpdatedDatasetInGroup()) {
                        getUiHandlers().goToDatasetsInGroup(getUrnsFromSelectedDatasetVersion(datasetVersionDtos));
                    } else {
                        getUiHandlers().showMessageMaxDatasetsExceeded();
                    }
                }
            }
        };
    }

    private String getUrnsFromSelectedDatasetVersion(List<DatasetVersionBaseDto> datasetVersionDtos) {
        List<String> selectedDatasetIdentifiers = new ArrayList<String>();
        for (DatasetVersionBaseDto datasetVersion : datasetVersionDtos) {
            selectedDatasetIdentifiers.add(UrnUtils.removePrefix(datasetVersion.getUrn()));
        }

        return PlaceRequestUtils.setListDatasetIdentifiers(selectedDatasetIdentifiers);
    }

    @Override
    protected ClickHandler getRejectValidationClickHandler() {
        return new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                final List<DatasetVersionBaseDto> datasetVersionDtos = StatisticalResourcesRecordUtils.getDatasetVersionBaseDtosFromListGridRecords(listGrid.getListGrid().getSelectedRecords());
                final ValidationRejectionWindow window = new ValidationRejectionWindow(getConstants().lifeCycleRejectValidation());
                window.show();
                window.getSave().addClickHandler(new com.smartgwt.client.widgets.form.fields.events.ClickHandler() {

                    @Override
                    public void onClick(com.smartgwt.client.widgets.form.fields.events.ClickEvent event) {
                        String reasonOfRejection = window.getReasonOfRejection();
                        window.markForDestroy();
                        getUiHandlers().rejectValidation(datasetVersionDtos, reasonOfRejection);
                    }
                });
            }
        };
    }

    // Publish

    @Override
    protected ClickHandler getPublishClickHandler() {
        return new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                List<DatasetVersionBaseDto> datasetVersionDtos = StatisticalResourcesRecordUtils.getDatasetVersionBaseDtosFromListGridRecords(listGrid.getListGrid().getSelectedRecords());
                getUiHandlers().publish(datasetVersionDtos);
            }
        };
    }

    // Version

    @Override
    protected void version(VersionTypeEnum versionType) {
        List<DatasetVersionBaseDto> datasetVersionDtos = StatisticalResourcesRecordUtils.getDatasetVersionBaseDtosFromListGridRecords(listGrid.getListGrid().getSelectedRecords());
        getUiHandlers().version(datasetVersionDtos, versionType);
    }

    // Import datasources

    private CustomToolStripButton createImportDatasourcesButton() {
        CustomToolStripButton importDatasourcesButton = new CustomToolStripButton(getConstants().actionLoadDatasourcesZip(),
                org.siemac.metamac.web.common.client.resources.GlobalResources.RESOURCE.importResource().getURL());
        importDatasourcesButton.setVisible(DatasetClientSecurityUtils.canImportDatasourcesInStatisticalOperation());
        importDatasourcesButton.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                importZipDatasourceWithMappingWindow.setStatisticalOperation(StatisticalResourcesDefaults.getSelectedStatisticalOperation().getCode());
                importZipDatasourceWithMappingWindow.show();
            }
        });

        return importDatasourcesButton;
    }

    //
    // LISTGRID ACTIONS
    //

    @Override
    protected boolean canCreate() {
        return DatasetClientSecurityUtils.canCreateDataset();
    }

    @Override
    protected boolean canDelete(ListGridRecord record) {
        return DatasetClientSecurityUtils.canDeleteDatasetVersion(getDtoFromRecord(record));
    }

    @Override
    protected boolean canSendToProductionValidation(ListGridRecord record) {
        return DatasetClientSecurityUtils.canSendDatasetVersionToProductionValidation(getDtoFromRecord(record));
    }

    @Override
    protected boolean canSendToDiffusionValidation(ListGridRecord record) {
        return DatasetClientSecurityUtils.canSendDatasetVersionToDiffusionValidation(getDtoFromRecord(record));
    }

    @Override
    protected boolean canRejectValidation(ListGridRecord record) {
        return DatasetClientSecurityUtils.canSendDatasetVersionToValidationRejected(getDtoFromRecord(record));
    }

    @Override
    protected boolean canPublish(ListGridRecord record) {
        return DatasetClientSecurityUtils.canPublishDatasetVersion(getDtoFromRecord(record));
    }

    @Override
    protected boolean canVersion(ListGridRecord record) {
        return DatasetClientSecurityUtils.canVersionDataset(getDtoFromRecord(record));
    }

    //
    // SEARCH
    //

    @Override
    protected BaseAdvancedSearchSectionStack createAdvacedSearchSectionStack() {
        searchSectionStack = new DatasetVersionSearchSectionStack();
        return searchSectionStack;
    }

    @Override
    public DatasetVersionWebCriteria getDatasetVersionWebCriteria() {
        return searchSectionStack.getDatasetVersionWebCriteria();
    }

    @Override
    public void setTemporalGranularitiesForSearchSection(GetTemporalGranularitiesListResult result) {
        searchSectionStack.setTemporalGranularities(result);
    }

    @Override
    public void setGeographicGranularitiesForSearchSection(GetGeographicalGranularitiesListResult result) {
        searchSectionStack.setGeographicalGranularities(result);
    }

    @Override
    public void setDsdsWithoutVersionForSearchSection(GetDsdsWithoutVersionPaginatedListResult result) {
        searchSectionStack.setDsdsWithoutVersion(result);
    }

    @Override
    public void setStatisticalOperationsForSearchSection(GetStatisticalOperationsPaginatedListResult result) {
        searchSectionStack.setStatisticalOperations(result);
    }

    private DatasetVersionBaseDto getDtoFromRecord(ListGridRecord record) {
        DatasetRecord datasetRecord = (DatasetRecord) record;
        return datasetRecord.getDatasetVersionBaseDto();
    }

    @Override
    public void setDataProviderSchemesForField(GetDataProviderSchemesPaginatedListResult result, SiemacMetadataExternalField field) {
        importZipDatasourceWithMappingWindow.setDataProviderSchemes(result.getDataProviderSchemes(), result.getFirstResultOut(), result.getTotalResults());
    }

    @Override
    public void setDataProviderForField(GetDataProviderPaginatedListResult result, SiemacMetadataExternalField field) {
        importZipDatasourceWithMappingWindow.setDataProvider(result.getDataProviders(), result.getFirstResultOut(), result.getTotalResults());

    }

    @Override
    public void setTemporalCodesForField(GetTemporalGranularitiesListResult result, DatasetMetadataExternalField field) {
        importZipDatasourceWithMappingWindow.setCodesForUpdateFrequency(result.getTemporalGranularities(), result.getFirstResultOut(), result.getTotalResults());
    }

}
