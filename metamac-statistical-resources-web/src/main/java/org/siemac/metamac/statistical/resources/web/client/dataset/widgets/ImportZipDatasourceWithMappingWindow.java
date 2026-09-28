package org.siemac.metamac.statistical.resources.web.client.dataset.widgets;

import static org.siemac.edatos.core.common.constants.shared.RegularExpressionConstants.END;
import static org.siemac.edatos.core.common.constants.shared.RegularExpressionConstants.START;
import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;
import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getMessages;
import static org.siemac.metamac.statistical.resources.web.client.widgets.forms.StatisticalResourcesFormUtils.getExternalItemsValue;
import static org.siemac.metamac.statistical.resources.web.shared.utils.StatisticalResourcesSharedTokens.UPLOAD_RESOURCE_TYPE;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.siemac.edatos.core.common.constants.shared.SDMXCommonRegExpV2_1;
import org.siemac.metamac.core.common.dto.ExternalItemDto;
import org.siemac.metamac.core.common.dto.InternationalStringDto;
import org.siemac.metamac.core.common.dto.LocalisedStringDto;
import org.siemac.metamac.core.common.util.shared.ArrayUtils;
import org.siemac.metamac.core.common.util.shared.StringUtils;
import org.siemac.metamac.statistical.resources.core.dto.VersionRationaleTypeDto;
import org.siemac.metamac.statistical.resources.core.enume.domain.NextVersionTypeEnum;
import org.siemac.metamac.statistical.resources.core.enume.domain.ProcStatusEnum;
import org.siemac.metamac.statistical.resources.core.enume.domain.VersionRationaleTypeEnum;
import org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb;
import org.siemac.metamac.statistical.resources.web.client.base.utils.SiemacMetadataExternalField;
import org.siemac.metamac.statistical.resources.web.client.base.widgets.SearchVersionRationaleTypeItem;
import org.siemac.metamac.statistical.resources.web.client.constants.StatisticalResourceWebConstants;
import org.siemac.metamac.statistical.resources.web.client.dataset.model.ds.DatasetDS;
import org.siemac.metamac.statistical.resources.web.client.dataset.utils.DatasetMetadataExternalField;
import org.siemac.metamac.statistical.resources.web.client.dataset.view.handlers.DatasetListUiHandlers;
import org.siemac.metamac.statistical.resources.web.client.model.ds.LifeCycleResourceDS;
import org.siemac.metamac.statistical.resources.web.client.model.ds.SiemacMetadataDS;
import org.siemac.metamac.statistical.resources.web.client.model.ds.VersionableResourceDS;
import org.siemac.metamac.statistical.resources.web.client.utils.CommonUtils;
import org.siemac.metamac.statistical.resources.web.shared.utils.ImportableResourceTypeEnum;
import org.siemac.metamac.statistical.resources.web.shared.utils.StatisticalResourcesSharedTokens;
import org.siemac.metamac.web.common.client.MetamacWebCommon;
import org.siemac.metamac.web.common.client.constants.CommonWebConstants;
import org.siemac.metamac.web.common.client.resources.GlobalResources;
import org.siemac.metamac.web.common.client.utils.CustomRequiredValidator;
import org.siemac.metamac.web.common.client.widgets.InformationLabel;
import org.siemac.metamac.web.common.client.widgets.TranslateToolStripButton;
import org.siemac.metamac.web.common.client.widgets.UploadResourceWithPreviewWindow;
import org.siemac.metamac.web.common.client.widgets.WarningLabel;
import org.siemac.metamac.web.common.client.widgets.form.CustomDynamicForm;
import org.siemac.metamac.web.common.client.widgets.form.fields.CustomSelectItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.I18nSelectItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.MultiLanguageRichTextEditorItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.external.SearchExternalItemSimpleItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.external.SearchSrmListItemWithSchemeFilterItem;
import org.siemac.metamac.web.common.client.widgets.form.utils.FormUtils;
import org.siemac.metamac.web.common.shared.criteria.MetamacWebCriteria;
import org.siemac.metamac.web.common.shared.criteria.SrmExternalResourceRestCriteria;
import org.siemac.metamac.web.common.shared.criteria.SrmItemRestCriteria;

import com.google.gwt.core.client.Scheduler;
import com.google.gwt.regexp.shared.MatchResult;
import com.google.gwt.regexp.shared.RegExp;
import com.smartgwt.client.types.Alignment;
import com.smartgwt.client.types.Overflow;
import com.smartgwt.client.widgets.events.ClickEvent;
import com.smartgwt.client.widgets.events.ClickHandler;
import com.smartgwt.client.widgets.form.DynamicForm;
import com.smartgwt.client.widgets.form.fields.FormItem;
import com.smartgwt.client.widgets.form.fields.HiddenItem;
import com.smartgwt.client.widgets.form.fields.TextItem;
import com.smartgwt.client.widgets.form.fields.UploadItem;
import com.smartgwt.client.widgets.toolbar.ToolStripButton;

public abstract class ImportZipDatasourceWithMappingWindow extends UploadResourceWithPreviewWindow {

    private DatasetListUiHandlers uiHandlers;

    private static int            formWidth          = 620;
    private static int            formWidthFields    = 400;
    private static int            formWidthToolStrip = formWidth;
    private static int            extraFormHeight    = 550;
    protected InformationLabel    informationLabel;
    protected WarningLabel        warningLabelSdmxPattern;
    TranslateToolStripButton      translateButton;

    private static final String[] REQUIRED_FIELDS    = new String[]{VersionableResourceDS.VERSION_RATIONALE_TYPES, VersionableResourceDS.NEXT_VERSION, VersionableResourceDS.DATE_NEXT_VERSION,
            LifeCycleResourceDS.PROC_STATUS};

    protected ImportZipDatasourceWithMappingWindow() {
        super(getConstants().actionLoadDatasource(), true, String.valueOf(formWidthToolStrip));
        addFieldsInMainForm();
        addFieldsInExtraForm();
        addRequiredFieldsInExtraForm(false, false);
    }

    @Override
    protected UploadForm buildMainUploadForm() {
        return new UploadDatasourceForm();
    }

    @Override
    protected CustomDynamicForm buildExtraForm() {
        CustomDynamicForm form = new CustomDynamicForm();
        form.setOverflow(Overflow.SCROLL);
        form.setHeight(extraFormHeight);
        form.setWidth(formWidth);
        form.setVisible(false);
        return form;
    }

    public void setStatisticalOperation(String statisticalOperationUrn) {
        ((HiddenItem) mainForm.getItem(StatisticalResourcesSharedTokens.UPLOAD_PARAM_OPERATION_CODE)).setDefaultValue(statisticalOperationUrn);
    }

    private void addFieldsInMainForm() {

        List<FormItem> itemsToAdd = new ArrayList<FormItem>();

        HiddenItem operationUrnItem = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_PARAM_OPERATION_CODE);

        HiddenItem mustBeZip = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_MUST_BE_ZIP_FILE);
        mustBeZip.setDefaultValue(true);

        HiddenItem resourceTypeItem = new HiddenItem(UPLOAD_RESOURCE_TYPE);
        resourceTypeItem.setDefaultValue(ImportableResourceTypeEnum.DATASOURCE.name());

        itemsToAdd.add(operationUrnItem);
        itemsToAdd.add(mustBeZip);

        itemsToAdd.addAll(addExtraFieldsToMainForm());

        mainForm.addFields(itemsToAdd.toArray(new HiddenItem[itemsToAdd.size()]));
    }

    private List<FormItem> addExtraFieldsToMainForm() {
        List<FormItem> extraItemsToAdd = new ArrayList<FormItem>();

        HiddenItem extraFields = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_HAS_EXTRA_FIELDS);
        extraFields.setDefaultValue(true);
        HiddenItem dataProviderItem = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_DATA_PROVIDER);
        HiddenItem versionRationaleTypeItem = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_VERSION_RATIONALE_TYPES);
        HiddenItem versionRationaleItem = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_VERSION_RATIONALE);
        HiddenItem nextVersionItem = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_NEXT_VERSION);
        HiddenItem nextVersionDate = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_DATE_NEXT_VERSION);
        HiddenItem nextUpdateDate = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_DATE_NEXT_UPDATE);
        HiddenItem updateFrequency = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_UPDATE_FREQUENCY);
        HiddenItem procStatus = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_PROC_STATUS);
        extraItemsToAdd.add(extraFields);
        extraItemsToAdd.add(dataProviderItem);
        extraItemsToAdd.add(versionRationaleTypeItem);
        extraItemsToAdd.add(versionRationaleItem);
        extraItemsToAdd.add(nextVersionItem);
        extraItemsToAdd.add(nextVersionDate);
        extraItemsToAdd.add(nextUpdateDate);
        extraItemsToAdd.add(updateFrequency);
        extraItemsToAdd.add(procStatus);
        return extraItemsToAdd;
    }

    private static Boolean isObservationalTimePeriod(String value) {
        String pattern = START + SDMXCommonRegExpV2_1.OBSERVATIONAL_TIME_PERIOD + END;
        RegExp patternObervationalTimePeriod = RegExp.compile(pattern, "g");
        MatchResult matcher = patternObervationalTimePeriod.exec(value);
        return matcher != null;

    }

    private boolean isDateInSdmxFormat(String date) {
        return StringUtils.isNotEmpty(date) && !Boolean.TRUE.equals(isObservationalTimePeriod(date)) ? false : true;
    }

    private void addFieldsInExtraForm() {

        List<FormItem> items = new ArrayList<FormItem>();

        items.addAll(addExtraFields());

        ToolStripButton uploadButton = new ToolStripButton(MetamacWebCommon.getConstants().accept(), GlobalResources.RESOURCE.success().getURL());
        uploadButton.setAlign(Alignment.CENTER);
        uploadButton.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                String dateNextUpdateValue = ((TextItem) extraForm.getItem(DatasetDS.DATE_NEXT_UPDATE)).getValueAsString();
                String dateNextVersion = ((TextItem) extraForm.getItem(DatasetDS.DATE_NEXT_VERSION)).getValueAsString();
                if (isDateInSdmxFormat(dateNextUpdateValue) && isDateInSdmxFormat(dateNextVersion)) {
                    submitIfValid();
                } else {
                    warningLabelSdmxPattern.show();
                }

            }
        });

        translateButton = createTranslateButton();

        toolStrip.addButton(uploadButton);
        toolStrip.addButton(translateButton);

        extraForm.setFields(items.toArray(new FormItem[items.size()]));

    }

    private void addRequiredFieldsInExtraForm(boolean isScheduledUpdate, boolean isUpdateFrequencyRequired) {
        extraForm.resetRequiredTitleSuffix();
        String[] requiredFields = REQUIRED_FIELDS;

        if (isScheduledUpdate) {
            requiredFields = ArrayUtils.addStringElementsToStringArray(REQUIRED_FIELDS, DatasetDS.DATE_NEXT_UPDATE);
        }

        if (isUpdateFrequencyRequired) {
            requiredFields = ArrayUtils.addStringElementsToStringArray(requiredFields, DatasetDS.UPDATE_FRECUENCY);
        }

        extraForm.setRequiredTitleSuffix(requiredFields);
    }

    private List<FormItem> addExtraFields() {

        List<FormItem> extraItemsToAdd = new ArrayList<FormItem>();
        extraItemsToAdd.add(addFieldDataProviderItem());
        extraItemsToAdd.add(addFieldSearchVersionRationaleTypeItem());
        extraItemsToAdd.add(addFieldVersionRationaleItem());
        extraItemsToAdd.add(addFieldNextVersion());
        extraItemsToAdd.add(addFieldNextVersionDate());
        extraItemsToAdd.add(addFieldNextUpdateDate());
        extraItemsToAdd.add(addFieldUpdateFrequencyItem());
        extraItemsToAdd.add(addFieldProcStatus());
        return extraItemsToAdd;
    }

    private TranslateToolStripButton createTranslateButton() {
        TranslateToolStripButton createTranslateButton = new TranslateToolStripButton();
        createTranslateButton.addClickHandler(new ClickHandler() {

            @Override
            public void onClick(ClickEvent event) {
                extraForm.setTranslationsShowed(translateButton.isSelected());
            }
        });
        createTranslateButton.setVisible(false);
        return createTranslateButton;
    }

    private TextItem addFieldNextVersionDate() {
        TextItem nextVersionDate = new TextItem(VersionableResourceDS.DATE_NEXT_VERSION, getConstants().versionableStatisticalResourceNextVersionDate());
        nextVersionDate.setTitleColSpan(2);
        return nextVersionDate;

    }

    private TextItem addFieldNextUpdateDate() {
        TextItem nextUpdateDate = new TextItem(DatasetDS.DATE_NEXT_UPDATE, getConstants().datasetDateNextUpdate());
        nextUpdateDate.setTitleColSpan(2);
        return nextUpdateDate;
    }

    private CustomSelectItem addFieldNextVersion() {
        final I18nSelectItem nextVersion = new I18nSelectItem(VersionableResourceDS.NEXT_VERSION, getConstants().versionableStatisticalResourceNextVersion(), NextVersionTypeEnum.values(),
                CommonUtils.NEXT_VERSION_TYPE_ENUM_PREFIX);
        nextVersion.setRequired(true);
        nextVersion.addChangeHandler(new com.smartgwt.client.widgets.form.fields.events.ChangeHandler() {

            @Override
            public void onChange(com.smartgwt.client.widgets.form.fields.events.ChangeEvent event) {
                String nextVersionValue = event.getValue().toString();
                TextItem dateNextVersion = ((TextItem) extraForm.getItem(VersionableResourceDS.DATE_NEXT_VERSION));
                TextItem dateNextUpdate = ((TextItem) extraForm.getItem(DatasetDS.DATE_NEXT_UPDATE));
                boolean isScheduleNextVersion = isScheduledNextVersion(nextVersionValue);
                boolean isNoUpdateNextVersion = isNotUpdatedNextVersion(nextVersionValue);
                if (isScheduleNextVersion) {
                    dateNextVersion.setRequired(true);
                    dateNextUpdate.setRequired(true);
                    dateNextVersion.show();

                } else {
                    if (Boolean.TRUE.equals(dateNextVersion.isVisible())) {
                        dateNextVersion.setRequired(false);
                        dateNextUpdate.setRequired(false);

                        dateNextVersion.clearValue();
                        dateNextVersion.hide();
                    }
                }
                setRequiredUpdateFrequencyField(isNoUpdateNextVersion);
                addRequiredFieldsInExtraForm(isScheduleNextVersion, !isNoUpdateNextVersion);

            }
        });
        nextVersion.setTitleColSpan(2);
        nextVersion.setWidth(formWidthFields);

        return nextVersion;
    }

    private void setRequiredUpdateFrequencyField(boolean isNoUpdateNextVersion) {
        SearchExternalItemSimpleItem updateFrequency = getFieldUpdateFrequency();
        if (isNoUpdateNextVersion) {
            updateFrequency.setRequired(false);
            updateFrequency.clearValue();
            updateFrequency.hide();
        } else {
            updateFrequency.setRequired(true);
            updateFrequency.show();
        }
    }

    private boolean isNotUpdatedNextVersion(String nextVersionValue) {
        return nextVersionValue == null || (NextVersionTypeEnum.NO_UPDATES.equals(NextVersionTypeEnum.valueOf(nextVersionValue)));
    }

    private boolean isScheduledNextVersion(String nextVersionValue) {
        return nextVersionValue != null && NextVersionTypeEnum.SCHEDULED_UPDATE.equals(NextVersionTypeEnum.valueOf(nextVersionValue));
    }

    private CustomSelectItem addFieldProcStatus() {
        List<ProcStatusEnum> allowedProcStatusList = new ArrayList<ProcStatusEnum>(Arrays.asList(ProcStatusEnum.values()));
        allowedProcStatusList.remove(ProcStatusEnum.VALIDATION_REJECTED);
        ProcStatusEnum[] allowedProcStatus = allowedProcStatusList.toArray(new ProcStatusEnum[allowedProcStatusList.size()]);
        final I18nSelectItem procStatus = new I18nSelectItem(LifeCycleResourceDS.PROC_STATUS, getConstants().lifeCycleStatisticalResourceProcStatus(), allowedProcStatus,
                CommonUtils.PROC_STATUS_ENUM_PREFIX);
        procStatus.setRequired(true);
        procStatus.setTitleColSpan(2);
        procStatus.setWidth(formWidthFields);

        return procStatus;
    }

    private SearchExternalItemSimpleItem addFieldUpdateFrequencyItem() {
        SearchExternalItemSimpleItem searchExternalItemSimpleItem = new SearchExternalItemSimpleItem(DatasetDS.UPDATE_FRECUENCY, getConstants().datasetUpdateFrequency(),
                StatisticalResourceWebConstants.FORM_LIST_MAX_RESULTS) {

            @Override
            protected void retrieveResources(int firstResult, int maxResults, MetamacWebCriteria webCriteria) {
                getUiHandlers().retrieveTemporalCodesForField(firstResult, maxResults, webCriteria, DatasetMetadataExternalField.UPDATE_FREQUENCY);
            }
        };
        searchExternalItemSimpleItem.setTitleColSpan(2);
        searchExternalItemSimpleItem.setWidth(formWidthFields);
        return searchExternalItemSimpleItem;

    }

    private MultiLanguageRichTextEditorItem addFieldVersionRationaleItem() {
        MultiLanguageRichTextEditorItem versionRationale = new MultiLanguageRichTextEditorItem(VersionableResourceDS.VERSION_RATIONALE,
                getConstants().versionableStatisticalResourceVersionRationale());
        versionRationale.setTitleColSpan(2);
        versionRationale.setWidth(formWidthFields);
        return versionRationale;

    }

    private SearchVersionRationaleTypeItem addFieldSearchVersionRationaleTypeItem() {
        final SearchVersionRationaleTypeItem searchVersionRationaleTypeItem = new SearchVersionRationaleTypeItem(VersionableResourceDS.VERSION_RATIONALE_TYPES,
                getConstants().versionableStatisticalResourceVersionRationaleTypes(), true);
        searchVersionRationaleTypeItem.setValidators(new CustomRequiredValidator() {

            @Override
            protected boolean condition(Object value) {
                return !searchVersionRationaleTypeItem.getSelectedVersionRationaleTypeDtos().isEmpty();
            }
        });
        searchVersionRationaleTypeItem.setWidth(formWidthFields);
        searchVersionRationaleTypeItem.setTitleColSpan(2);
        return searchVersionRationaleTypeItem;
    }

    private List<VersionRationaleTypeDto> getDefaultVersionRationaleType() {
        List<VersionRationaleTypeDto> versionRationaleTypesDto = new ArrayList<VersionRationaleTypeDto>();
        versionRationaleTypesDto.add(new VersionRationaleTypeDto(VersionRationaleTypeEnum.MINOR_DATA_UPDATE));
        return versionRationaleTypesDto;
    }

    // ***************************************************************************************
    // DATA PROVIDER
    // ***************************************************************************************

    public void setDataProvider(List<ExternalItemDto> items, int firstResult, int totalResults) {
        SearchSrmListItemWithSchemeFilterItem dataProviderItem = (SearchSrmListItemWithSchemeFilterItem) extraForm.getItem(SiemacMetadataDS.DATA_PROVIDER);
        dataProviderItem.setResources(items, firstResult, totalResults);
    }

    public void setDataProviderSchemes(List<ExternalItemDto> items, int firstResult, int totalResults) {
        SearchSrmListItemWithSchemeFilterItem dataProviderItem = (SearchSrmListItemWithSchemeFilterItem) extraForm.getItem(SiemacMetadataDS.DATA_PROVIDER);
        dataProviderItem.setFilterResources(items, firstResult, totalResults);
    }

    private SearchSrmListItemWithSchemeFilterItem addFieldDataProviderItem() {
        SearchSrmListItemWithSchemeFilterItem searchSrmListItemWithSchemeFilterItem = new SearchSrmListItemWithSchemeFilterItem(SiemacMetadataDS.DATA_PROVIDER,
                getConstants().siemacMetadataStatisticalResourceDataProvider(), CommonWebConstants.FORM_LIST_MAX_RESULTS) {

            @Override
            protected void retrieveItemSchemes(int firstResult, int maxResults, SrmExternalResourceRestCriteria webCriteria) {
                getUiHandlers().retrieveDataProviderSchemes(firstResult, maxResults, webCriteria, SiemacMetadataExternalField.DATA_PROVIDER);
            }

            @Override
            protected void retrieveItems(int firstResult, int maxResults, SrmItemRestCriteria webCriteria) {
                getUiHandlers().retrieveDataProviderUnits(firstResult, maxResults, webCriteria, SiemacMetadataExternalField.DATA_PROVIDER);
            }
        };

        searchSrmListItemWithSchemeFilterItem.setWidth(formWidthFields);
        searchSrmListItemWithSchemeFilterItem.setTitleColSpan(2);
        return searchSrmListItemWithSchemeFilterItem;
    }

    private SearchExternalItemSimpleItem getFieldUpdateFrequency() {
        return (SearchExternalItemSimpleItem) extraForm.getItem(DatasetDS.UPDATE_FRECUENCY);
    }
    // UPDATE FREQUENCY
    public void setCodesForUpdateFrequency(List<ExternalItemDto> items, int firstResult, int totalResults) {
        getFieldUpdateFrequency().setResources(items, firstResult, totalResults);
    }

    public void setUiHandlers(DatasetListUiHandlers uiHandlers) {
        this.uiHandlers = uiHandlers;
    }

    private DatasetListUiHandlers getUiHandlers() {
        return uiHandlers;
    }

    @Override
    protected void copyHiddenValuesToMainForm(UploadForm mainForm, DynamicForm extraForm) {
        setFormFieldDataProviderItem();
        setFormFieldVersionRationaleTypeItem();
        setFormFieldVersionRationaleItem();
        setFormFieldNextVersion();
        setFormFieldDateNextVersion();
        setFormFieldDateNextUpdate();
        setFormFieldUpdateFrequencyItem();
        setFormFieldProcStatus();

    }

    private void setFormFieldProcStatus() {
        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_PROC_STATUS, getFieldProcStatus());
    }

    private String getFieldProcStatus() {
        return !StringUtils.isBlank(extraForm.getValueAsString(LifeCycleResourceDS.PROC_STATUS)) ? extraForm.getValueAsString(LifeCycleResourceDS.PROC_STATUS) : null;
    }

    private void setFormFieldNextVersion() {
        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_NEXT_VERSION, getFieldNextVersion());
    }

    private String getFieldNextVersion() {
        return !StringUtils.isBlank(extraForm.getValueAsString(VersionableResourceDS.NEXT_VERSION)) ? extraForm.getValueAsString(VersionableResourceDS.NEXT_VERSION) : null;
    }

    private void setFormFieldDateNextVersion() {
        String nextVersionValue = getFieldNextVersion();
        String dateNextVersionValue = null;
        if (nextVersionValue != null && NextVersionTypeEnum.SCHEDULED_UPDATE.equals(NextVersionTypeEnum.valueOf(nextVersionValue))) {
            dateNextVersionValue = ((TextItem) extraForm.getItem(VersionableResourceDS.DATE_NEXT_VERSION)).getValueAsString();
        }
        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_DATE_NEXT_VERSION, dateNextVersionValue);
    }

    private void setFormFieldDateNextUpdate() {
        String dateNextUpdateValue = ((TextItem) extraForm.getItem(DatasetDS.DATE_NEXT_UPDATE)).getValueAsString();
        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_DATE_NEXT_UPDATE, dateNextUpdateValue);
    }

    private void setFormFieldVersionRationaleTypeItem() {
        List<VersionRationaleTypeDto> versionRationaleTypeDto = new ArrayList<VersionRationaleTypeDto>();
        versionRationaleTypeDto.addAll(((SearchVersionRationaleTypeItem) extraForm.getItem(VersionableResourceDS.VERSION_RATIONALE_TYPES)).getSelectedVersionRationaleTypeDtos());

        StringBuilder versionRationaleTypes = new StringBuilder();
        for (VersionRationaleTypeDto item : versionRationaleTypeDto) {
            if (versionRationaleTypes.length() != 0) {
                versionRationaleTypes.append(",");
            }
            versionRationaleTypes.append(item.getValue().getName());
        }

        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_VERSION_RATIONALE_TYPES, versionRationaleTypes.toString());
    }

    /*
     * InternationalStringDto serialization example : [es#spanish language|en#English language|ca#cat language]
     */
    private void setFormFieldVersionRationaleItem() {
        InternationalStringDto versionRationale = extraForm.getValueAsInternationalStringDto(DatasetDS.VERSION_RATIONALE);

        if (versionRationale != null) {
            StringBuilder versionRationaleToString = new StringBuilder();
            for (LocalisedStringDto localisedString : versionRationale.getTexts()) {

                if (versionRationaleToString.length() != 0) {
                    versionRationaleToString.append("|");
                }

                versionRationaleToString.append(localisedString.getLocale());
                versionRationaleToString.append("#");
                versionRationaleToString.append(localisedString.getLabel());
            }

            mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_VERSION_RATIONALE, versionRationaleToString.toString());
        }
    }

    private void setFormFieldDataProviderItem() {
        List<ExternalItemDto> dataProvidersDto = new ArrayList<ExternalItemDto>();
        dataProvidersDto.addAll(getExternalItemsValue(extraForm.getItem(SiemacMetadataDS.DATA_PROVIDER)));
        StringBuilder dataProviders = new StringBuilder();
        for (ExternalItemDto item : dataProvidersDto) {
            if (dataProviders.length() != 0) {
                dataProviders.append(",");
            }
            dataProviders.append(item.getUrn());
        }

        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_DATA_PROVIDER, dataProviders.toString());
    }

    private void setFormFieldUpdateFrequencyItem() {
        String nextVersionValue = getFieldNextVersion();
        ExternalItemDto temporalDate = null;
        if (nextVersionValue != null && !NextVersionTypeEnum.NO_UPDATES.equals(NextVersionTypeEnum.valueOf(nextVersionValue))) {
            temporalDate = FormUtils.getValueAsExternalItemDto(extraForm, DatasetDS.UPDATE_FRECUENCY);
        }
        mainForm.setValue(StatisticalResourcesSharedTokens.UPLOAD_UPDATE_FREQUENCY, temporalDate != null ? temporalDate.getUrn() : null);
    }

    @Override
    protected void onPreviewComplete(String response) {
        extraForm.clearValues();
        clearExtraFormValues();
        toolStrip.setVisible(true);
        extraForm.setVisible(true);
        informationLabel.setVisible(true);
        translateButton.setVisible(true);
    }

    @Override
    public String getRelativeURL(String url) {
        return StatisticalResourcesWeb.getRelativeURL(url);
    }

    @Override
    protected void onPreviewFailed(String errorMessage) {
        uploadFailed(errorMessage);
    }

    @Override
    protected void onSubmitComplete(String response) {
        uploadSuccess(response);
    }

    @Override
    protected void onSubmitFailed(String errorMessage) {
        uploadFailed(errorMessage);
    }

    protected abstract void uploadFailed(String error);
    protected abstract void uploadSuccess(String message);

    @Override
    public void show() {
        clearExtraFormValues();
        toolStrip.hide();
        extraForm.hide();
        informationLabel.hide();
        translateButton.hide();
        super.show();
    }

    private void clearExtraFormValues() {
        this.mainForm.setTranslationsShowed(false);
        SearchSrmListItemWithSchemeFilterItem dataProviderItem = (SearchSrmListItemWithSchemeFilterItem) extraForm.getItem(SiemacMetadataDS.DATA_PROVIDER);
        dataProviderItem.clearRelatedResourceList();

        SearchVersionRationaleTypeItem searchVersionRationaleTypeItem = ((SearchVersionRationaleTypeItem) extraForm.getItem(VersionableResourceDS.VERSION_RATIONALE_TYPES));
        searchVersionRationaleTypeItem.setVersionRationaleTypes(getDefaultVersionRationaleType());

        MultiLanguageRichTextEditorItem versionRationale = ((MultiLanguageRichTextEditorItem) extraForm.getItem(VersionableResourceDS.VERSION_RATIONALE));
        versionRationale.clearValue();

        CustomSelectItem nextVersion = ((CustomSelectItem) extraForm.getItem(VersionableResourceDS.NEXT_VERSION));
        nextVersion.clearValue();

        TextItem nextVersionDate = ((TextItem) extraForm.getItem(VersionableResourceDS.DATE_NEXT_VERSION));
        nextVersionDate.setRequired(false);
        nextVersionDate.clearValue();
        nextVersionDate.hide();

        TextItem nextUpdateDate = ((TextItem) extraForm.getItem(DatasetDS.DATE_NEXT_UPDATE));
        nextUpdateDate.setRequired(false);
        nextUpdateDate.clearValue();

        SearchExternalItemSimpleItem updateFrequency = getFieldUpdateFrequency();
        updateFrequency.setRequired(false);
        updateFrequency.clearValue();
        updateFrequency.hide();

        addRequiredFieldsInExtraForm(false, false);

        warningLabelSdmxPattern.hide();
    }

    private class UploadDatasourceForm extends UploadForm {

        private UploadItem uploadItem;

        private void buildWarningSdmxDatePatternLabel() {
            warningLabelSdmxPattern = new WarningLabel(getMessages().datasetsSdmxPatternFields());
            warningLabelSdmxPattern.setWidth(formWidth);
            warningLabelSdmxPattern.setMargin(5);
            warningLabelSdmxPattern.hide();
            body.addMember(warningLabelSdmxPattern);
        }

        private void buildInformationLabel() {
            informationLabel = new InformationLabel(getMessages().datasourceImportationInfoLifeCicleRestrictionsMessage());
            informationLabel.setWidth(formWidth);
            informationLabel.setMargin(5);
            informationLabel.hide();
            body.addMember(informationLabel);
        }

        public UploadDatasourceForm() {
            super();
            this.setWidth(620);
            uploadItem = new UploadItem("file-name");
            uploadItem.setWidth(formWidth);
            uploadItem.setTitle(getConstants().datasetDatasource());
            uploadItem.setTitleColSpan(2);
            uploadItem.setWidth(formWidthFields);
            buildInformationLabel();
            buildWarningSdmxDatePatternLabel();

            uploadItem.addChangeHandler(new com.smartgwt.client.widgets.form.fields.events.ChangeHandler() {

                @Override
                public void onChange(com.smartgwt.client.widgets.form.fields.events.ChangeEvent event) {
                    Scheduler.get().scheduleDeferred(new Scheduler.ScheduledCommand() {

                        @Override
                        public void execute() {
                            submitPreviewIfValid();
                            warningLabel.hide();
                        }
                    });
                }
            });

            HiddenItem datasetVersionUrnItem = new HiddenItem(StatisticalResourcesSharedTokens.UPLOAD_PARAM_DATASET_VERSION_URN);

            setFields(uploadItem, datasetVersionUrnItem);
        }

        @Override
        public UploadItem getUploadItem() {
            return uploadItem;
        }

    }
}
