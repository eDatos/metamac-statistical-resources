package org.siemac.metamac.statistical.resources.web.client.widgets.windows;

import static org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb.getConstants;

import org.siemac.metamac.web.common.client.MetamacWebCommon;
import org.siemac.metamac.web.common.client.resources.GlobalResources;
import org.siemac.metamac.web.common.client.widgets.form.CustomDynamicForm;
import org.siemac.metamac.web.common.client.widgets.form.fields.CustomButtonItem;
import org.siemac.metamac.web.common.client.widgets.form.fields.RequiredTextItem;

import com.smartgwt.client.types.TitleOrientation;
import com.smartgwt.client.widgets.Label;
import com.smartgwt.client.widgets.Window;
import com.smartgwt.client.widgets.events.CloseClickEvent;
import com.smartgwt.client.widgets.events.CloseClickHandler;
import com.smartgwt.client.widgets.events.VisibilityChangedEvent;
import com.smartgwt.client.widgets.events.VisibilityChangedHandler;
import com.smartgwt.client.widgets.form.fields.events.HasClickHandlers;
import com.smartgwt.client.widgets.layout.VLayout;

public class DeleteDatasetVersionDataWindow extends Window {

    private static final int    WINDOW_WIDTH = 600;
    private static final String FIELD_URN    = "dataset-version-urn-delete-data";
    private static final String FIELD_ACCEPT = "accept-delete-data";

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
        urnItem.setTitleOrientation(TitleOrientation.TOP);
        urnItem.setWidth("*");

        CustomButtonItem acceptItem = new CustomButtonItem(FIELD_ACCEPT, MetamacWebCommon.getConstants().accept());

        form = new CustomDynamicForm();
        form.setWidth100();
        form.setNumCols(1);
        form.setMargin(5);
        form.setFields(urnItem, acceptItem);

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

    public String getDatasetVersionUrn() {
        String urn = form.getValueAsString(FIELD_URN);
        return urn != null ? urn.trim() : null;
    }
}
