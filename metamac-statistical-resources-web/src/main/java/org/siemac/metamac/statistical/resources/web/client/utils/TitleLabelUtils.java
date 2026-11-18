package org.siemac.metamac.statistical.resources.web.client.utils;

import org.siemac.metamac.core.common.util.shared.StringUtils;
import org.siemac.metamac.web.common.client.widgets.TitleLabel;
import org.siemac.metamac.web.common.client.widgets.form.ViewMainFormLayout;

import com.google.gwt.safehtml.shared.SafeHtmlUtils;

public class TitleLabelUtils {

    private TitleLabelUtils() {
    }

    public static void setTitleLabelContentsWithEllipsis(ViewMainFormLayout mainFormLayout, String contents) {
        String escapedContents = contents != null ? SafeHtmlUtils.htmlEscape(contents) : StringUtils.EMPTY;
        mainFormLayout.setTitleLabelContents("<div class=\"ellipsisContainer\"><div class=\"ellipsisText\">" + escapedContents + "</div></div>");

        TitleLabel titleLabel = mainFormLayout.getTitleLabel();
        titleLabel.setHoverWidth(1);
        titleLabel.setHoverWrap(false);
        titleLabel.setPrompt(StringUtils.isBlank(escapedContents) ? null : "<div class=\"titleLabelHover\">" + escapedContents + "</div>");
    }
}
