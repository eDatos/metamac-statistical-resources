package org.siemac.metamac.statistical.resources.web.client;

import org.siemac.metamac.web.common.client.utils.I18nMessagesBundle;

import com.google.gwt.core.client.GWT;
import com.google.gwt.resources.client.ClientBundle;
import com.google.gwt.resources.client.TextResource;

public interface StatisticalResourcesEnumBundle extends ClientBundle, I18nMessagesBundle {

    StatisticalResourcesEnumBundle ENUM_BUNDLE = GWT.create(StatisticalResourcesEnumBundle.class);

    @Source("StatisticalResourcesWebCoreMessages_es.properties")
    TextResource messagesEs();

    @Source("StatisticalResourcesWebCoreMessages_en.properties")
    TextResource messagesEn();

    @Source("StatisticalResourcesWebCoreMessages_ca.properties")
    TextResource messagesCa();

    @Source("StatisticalResourcesWebCoreMessages_pt.properties")
    TextResource messagesPt();
}
