package org.siemac.metamac.statistical.resources.web.client.widgets.windows;

import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;

import org.siemac.metamac.core.common.dto.InternationalStringDto;
import org.siemac.metamac.web.common.client.MetamacWebCommon;
import org.siemac.metamac.web.common.client.resources.GlobalResources;
import org.siemac.metamac.web.common.client.widgets.form.CustomDynamicForm;
import org.siemac.metamac.web.common.client.widgets.form.fields.CustomButtonItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.MultiLanguageRichTextEditorItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.RequiredTextItem;

import com.smartgwt.client.widgets.Label;
import com.smartgwt.client.widgets.Window;
import com.smartgwt.client.widgets.events.CloseClickEvent;
import com.smartgwt.client.widgets.events.CloseClickHandler;
import com.smartgwt.client.widgets.events.VisibilityChangedEvent;
import com.smartgwt.client.widgets.events.VisibilityChangedHandler;
import com.smartgwt.client.widgets.form.fields.events.HasClickHandlers;
import com.smartgwt.client.widgets.layout.VLayout;

public class DeleteDatasetVersionDataWindow extends Window {

    private static final int    WINDOW_WIDTH           = 600;
    private static final int    TITLE_WIDTH            = 190;
    private static final int    FIELD_WIDTH            = 380;
    private static final int    TRANSLATION_ICON_WIDTH = 34;
    private static final String FIELD_URN              = "dataset-version-urn-delete-data";
    private static final String FIELD_JUSTIFICATION    = "justification-delete-data";
    private static final String FIELD_ACCEPT           = "accept-delete-data";

    private CustomDynamicForm   form;

    public DeleteDatasetVersionDataWindow(String title, String message) {
        super();
        setWidth(WINDOW_WIDTH);
        setAutoSize(true);
        setTitle(title);
        setShowMinimizeButton(false);
        setIsModal(true);
        setShowModalMask(true);
        setAutoCenter(true);
        addCloseClickHandler(new CloseClickHandler() {

            @Override
            public void onCloseClick(CloseClickEvent event) {
                hide();
            }
        });
        addVisibilityChangedHandler(new VisibilityChangedHandler() {

            @Override
            public void onVisibilityChanged(VisibilityChangedEvent event) {
                if (event.getIsVisible()) {
                    form.clearValues();
                }
            }
        });

        Label label = new Label(message);
        label.setWidth100();
        label.setAutoHeight();
        label.setIcon(GlobalResources.RESOURCE.info().getURL());
        label.setIconSize(32);
        label.setIconSpacing(10);
        label.setMargin(10);

        RequiredTextItem urnItem = new RequiredTextItem(FIELD_URN, getConstants().deleteDatasetVersionDataUrn());
        urnItem.setWidth(FIELD_WIDTH + TRANSLATION_ICON_WIDTH);

        MultiLanguageRichTextEditorItem justificationItem = new MultiLanguageRichTextEditorItem(FIELD_JUSTIFICATION, getConstants().deleteDatasetVersionDataJustification());
        justificationItem.setWidth(FIELD_WIDTH);

        CustomButtonItem acceptItem = new CustomButtonItem(FIELD_ACCEPT, MetamacWebCommon.getConstants().accept());
        acceptItem.setColSpan(2);

        form = new CustomDynamicForm();
        form.setWidth100();
        form.setMargin(5);
        form.setNumCols(2);
        form.setColWidths(TITLE_WIDTH, "*");
        form.setFields(urnItem, justificationItem, acceptItem);

        VLayout layout = new VLayout();
        layout.setWidth100();
        layout.setAutoHeight();
        layout.addMember(label);
        layout.addMember(form);

        addItem(layout);
    }

    public boolean validate() {
        return form.validate();
    }

    public HasClickHandlers getDeleteButtonHandlers() {
        return form.getItem(FIELD_ACCEPT);
    }

    public InternationalStringDto getJustification() {
        return form.getValueAsInternationalStringDto(FIELD_JUSTIFICATION);
    }

    public String getDatasetVersionUrn() {
        String urn = form.getValueAsString(FIELD_URN);
        return urn != null ? urn.trim() : null;
    }
}
