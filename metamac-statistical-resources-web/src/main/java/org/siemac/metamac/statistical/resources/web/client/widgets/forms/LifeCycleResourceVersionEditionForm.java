package org.siemac.metamac.statistical.resources.web.client.widgets.forms;

import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;

import java.util.List;

import org.siemac.metamac.core.common.util.shared.StringUtils;
import org.siemac.metamac.statistical.resources.core.base.checks.MetadataEditionChecks;
import org.siemac.metamac.statistical.resources.core.dto.LifeCycleStatisticalResourceDto;
import org.siemac.metamac.statistical.resources.core.dto.VersionRationaleTypeDto;
import org.siemac.metamac.statistical.resources.core.enume.domain.NextVersionTypeEnum;
import org.siemac.metamac.statistical.resources.web.client.base.widgets.SearchVersionRationaleTypeItem;
import org.siemac.metamac.statistical.resources.web.client.dataset.widgets.utils.DatasetWidgetsUtil;
import org.siemac.metamac.statistical.resources.web.client.model.ds.VersionableResourceDS;
import org.siemac.metamac.statistical.resources.web.client.utils.CommonUtils;
import org.siemac.metamac.web.common.client.utils.CustomRequiredValidator;
import org.siemac.metamac.web.common.client.utils.DateUtils;
import org.siemac.metamac.web.common.client.utils.FormItemUtils;
import org.siemac.metamac.web.common.client.widgets.form.GroupDynamicForm;
import org.siemac.metamac.web.common.client.widgets.form.fields.CustomDatePickerItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.I18nSelectItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.MultiLanguageRichTextEditorItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.ViewTextItem;

import com.smartgwt.client.widgets.form.DynamicForm;
import com.smartgwt.client.widgets.form.FormItemIfFunction;
import com.smartgwt.client.widgets.form.fields.FormItem;

public class LifeCycleResourceVersionEditionForm extends GroupDynamicForm {

    CustomDatePickerItem                      nextVersionDate;
    protected LifeCycleStatisticalResourceDto lifeCycleStatisticalResourceDto;

    public LifeCycleResourceVersionEditionForm() {
        super(getConstants().formVersion());
        init(false);
    }

    public LifeCycleResourceVersionEditionForm(boolean isMultipleUpdate) {
        super(getConstants().formVersion());
        init(isMultipleUpdate);

    }

    private void init(boolean isMultipleUpdate) {

        ViewTextItem versionLogic = new ViewTextItem(VersionableResourceDS.VERSION, getConstants().versionableStatisticalResourceVersionLogic());
        versionLogic.setShowIfCondition(DatasetWidgetsUtil.getIsSingleUpdateFunction(isMultipleUpdate));

        final SearchVersionRationaleTypeItem versionRationaleTypeItem = new SearchVersionRationaleTypeItem(VersionableResourceDS.VERSION_RATIONALE_TYPES,
                getConstants().versionableStatisticalResourceVersionRationaleTypes(), true);
        versionRationaleTypeItem.setShowIfCondition(getVersionRationaleTypesFormItemIfFunction());
        versionRationaleTypeItem.setValidators(new CustomRequiredValidator() {

            @Override
            protected boolean condition(Object value) {
                if (CommonUtils.isResourceInProductionValidationOrGreaterProcStatus(lifeCycleStatisticalResourceDto.getProcStatus())) {
                    return versionRationaleTypeItem.getSelectedVersionRationaleTypeDtos().size() > 0;
                }
                return true;
            }
        });

        SearchVersionRationaleTypeItem staticVersionRationaleTypeItem = new SearchVersionRationaleTypeItem(VersionableResourceDS.VERSION_RATIONALE_TYPES_VIEW,
                getConstants().versionableStatisticalResourceVersionRationaleTypes(), false);
        staticVersionRationaleTypeItem.setShowIfCondition(getStaticVersionRationaleTypesFormItemIfFunction());

        MultiLanguageRichTextEditorItem versionRationale = new MultiLanguageRichTextEditorItem(VersionableResourceDS.VERSION_RATIONALE,
                getConstants().versionableStatisticalResourceVersionRationale());
        versionRationale.setValidators(new CustomRequiredValidator() {

            @Override
            protected boolean condition(Object value) {
                if (CommonUtils.isResourceInProductionValidationOrGreaterProcStatus(lifeCycleStatisticalResourceDto.getProcStatus())) {
                    List<VersionRationaleTypeDto> types = versionRationaleTypeItem.getSelectedVersionRationaleTypeDtos();
                    if (CommonUtils.containsMinorErrataVersionRationaleType(types)) {
                        MultiLanguageRichTextEditorItem versionRationale = (MultiLanguageRichTextEditorItem) getField(VersionableResourceDS.VERSION_RATIONALE);
                        return versionRationale.rebuildInternationalStringRecord().getInternationalStringDto() != null;
                    }
                }
                return true;
            }
        });

        ViewTextItem validFrom = new ViewTextItem(VersionableResourceDS.VALID_FROM, getConstants().versionableStatisticalResourceValidFrom());
        validFrom.setShowIfCondition(DatasetWidgetsUtil.getIsSingleUpdateFunction(isMultipleUpdate));
        validFrom.setCanEdit(false);

        ViewTextItem validTo = new ViewTextItem(VersionableResourceDS.VALID_TO, getConstants().versionableStatisticalResourceValidTo());
        validTo.setShowIfCondition(DatasetWidgetsUtil.getIsSingleUpdateFunction(isMultipleUpdate));
        validTo.setCanEdit(false);

        final I18nSelectItem nextVersion = new I18nSelectItem(VersionableResourceDS.NEXT_VERSION, getConstants().versionableStatisticalResourceNextVersion(), NextVersionTypeEnum.values(),
                CommonUtils.NEXT_VERSION_TYPE_ENUM_PREFIX);
        nextVersion.setAllowEmptyValue(true);
        nextVersion.addChangedHandler(FormItemUtils.getMarkForRedrawChangedHandler(this));
        nextVersion.setValidators(new CustomRequiredValidator() {

            @Override
            protected boolean condition(Object value) {
                return CommonUtils.isResourceInProductionValidationOrGreaterProcStatus(lifeCycleStatisticalResourceDto.getProcStatus()) ? !StringUtils.isBlank(nextVersion.getValueAsString()) : true;
            }
        });

        nextVersionDate = createFieldDateNextVersion();
        nextVersionDate.setShowIfCondition(getNextVersionDateFormItemIfFunction());

        setFields(versionLogic, versionRationaleTypeItem, staticVersionRationaleTypeItem, versionRationale, validFrom, validTo, nextVersion, nextVersionDate);
    }

    private CustomDatePickerItem createFieldDateNextVersion() {
        CustomDatePickerItem customDatePickerItem = new CustomDatePickerItem(VersionableResourceDS.DATE_NEXT_VERSION, getConstants().versionableStatisticalResourceNextVersionDate(), false, false,
                CommonUtils.getDateFormatTypeHashMap());
        customDatePickerItem.defaultDateType();
        return customDatePickerItem;
    }

    public void setLifeCycleStatisticalResourceDto(LifeCycleStatisticalResourceDto lifeCycleStatisticalResourceDto) {
        this.lifeCycleStatisticalResourceDto = lifeCycleStatisticalResourceDto;

        setValue(VersionableResourceDS.VERSION, lifeCycleStatisticalResourceDto.getVersionLogic());

        ((SearchVersionRationaleTypeItem) getItem(VersionableResourceDS.VERSION_RATIONALE_TYPES)).setVersionRationaleTypes(lifeCycleStatisticalResourceDto.getVersionRationaleTypes());
        ((SearchVersionRationaleTypeItem) getItem(VersionableResourceDS.VERSION_RATIONALE_TYPES_VIEW)).setVersionRationaleTypes(lifeCycleStatisticalResourceDto.getVersionRationaleTypes());

        setValue(VersionableResourceDS.VERSION_RATIONALE, lifeCycleStatisticalResourceDto.getVersionRationale());
        setValue(VersionableResourceDS.VALID_FROM, DateUtils.getFormattedDateTime(lifeCycleStatisticalResourceDto.getValidFrom()));
        setValue(VersionableResourceDS.VALID_TO, DateUtils.getFormattedDateTime(lifeCycleStatisticalResourceDto.getValidTo()));
        setValue(VersionableResourceDS.NEXT_VERSION, lifeCycleStatisticalResourceDto.getNextVersion() != null ? lifeCycleStatisticalResourceDto.getNextVersion().name() : null);
        nextVersionDate.setValue(lifeCycleStatisticalResourceDto.getNextVersionDate());

        markForRedraw();
    }

    public LifeCycleStatisticalResourceDto getLifeCycleStatisticalResourceDto(LifeCycleStatisticalResourceDto lifeCycleStatisticalResourceDto) {

        lifeCycleStatisticalResourceDto.getVersionRationaleTypes().clear();
        lifeCycleStatisticalResourceDto.getVersionRationaleTypes()
                .addAll(((SearchVersionRationaleTypeItem) getItem(VersionableResourceDS.VERSION_RATIONALE_TYPES)).getSelectedVersionRationaleTypeDtos());

        lifeCycleStatisticalResourceDto.setVersionRationale(getValueAsInternationalStringDto(VersionableResourceDS.VERSION_RATIONALE));
        lifeCycleStatisticalResourceDto
                .setNextVersion(!StringUtils.isBlank(getValueAsString(VersionableResourceDS.NEXT_VERSION)) ? NextVersionTypeEnum.valueOf(getValueAsString(VersionableResourceDS.NEXT_VERSION)) : null);
        lifeCycleStatisticalResourceDto.setNextVersionDate(((CustomDatePickerItem) getItem(VersionableResourceDS.DATE_NEXT_VERSION)).getValue());
        return lifeCycleStatisticalResourceDto;
    }

    protected FormItemIfFunction getNextVersionDateFormItemIfFunction() {
        return new FormItemIfFunction() {

            @Override
            public boolean execute(FormItem item, Object value, DynamicForm form) {
                return isNextVersionScheduledUpdate();
            }
        };
    }

    protected boolean isNextVersionScheduledUpdate() {
        String nextVersionValue = getValueAsString(VersionableResourceDS.NEXT_VERSION);
        return StringUtils.equals(NextVersionTypeEnum.SCHEDULED_UPDATE.toString(), nextVersionValue);
    }

    protected FormItemIfFunction getUpdateFrecuencyFormItemIfFunction() {
        return new FormItemIfFunction() {

            @Override
            public boolean execute(FormItem item, Object value, DynamicForm form) {
                return isNextVersionScheduledNecessary();
            }
        };
    }

    protected boolean isNextVersionScheduledNecessary() {
        String nextVersionValue = this.getValueAsString(VersionableResourceDS.NEXT_VERSION);
        return StringUtils.equals(NextVersionTypeEnum.SCHEDULED_UPDATE.name(), nextVersionValue) || StringUtils.equals(NextVersionTypeEnum.NON_SCHEDULED_UPDATE.name(), nextVersionValue);
    }

    // ------------------------------------------------------------------------------------------------------------
    // FORM ITEM IF FUNCTIONS
    // ------------------------------------------------------------------------------------------------------------

    // VERSION RATIONALE TYPES

    private FormItemIfFunction getVersionRationaleTypesFormItemIfFunction() {
        return new FormItemIfFunction() {

            @Override
            public boolean execute(FormItem item, Object value, DynamicForm form) {
                return MetadataEditionChecks.canVersionRationaleTypesBeEdited(lifeCycleStatisticalResourceDto.getVersionLogic());
            }
        };
    }

    private FormItemIfFunction getStaticVersionRationaleTypesFormItemIfFunction() {
        return new FormItemIfFunction() {

            @Override
            public boolean execute(FormItem item, Object value, DynamicForm form) {
                return !MetadataEditionChecks.canVersionRationaleTypesBeEdited(lifeCycleStatisticalResourceDto.getVersionLogic());
            }
        };
    }

}
