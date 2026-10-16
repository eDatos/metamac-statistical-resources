package org.siemac.metamac.statistical.resources.web.client.administration.model.ds;

import org.siemac.metamac.statistical.resources.web.client.StatisticalResourcesWeb;

import com.smartgwt.client.data.DataSource;
import com.smartgwt.client.data.fields.DataSourceTextField;

public class AuditEventDS extends DataSource {

    public static final String ID            = "audit-event-id";
    public static final String USER          = "audit-event-user";
    public static final String DATE          = "audit-event-date";
    public static final String URN           = "audit-event-urn";
    public static final String JUSTIFICATION = "audit-event-justification";

    public AuditEventDS() {
        DataSourceTextField id = new DataSourceTextField(ID);
        id.setPrimaryKey(true);
        addField(id);

        DataSourceTextField date = new DataSourceTextField(DATE, StatisticalResourcesWeb.getConstants().auditEventDate());
        addField(date);

        DataSourceTextField user = new DataSourceTextField(USER, StatisticalResourcesWeb.getConstants().auditEventUser());
        addField(user);

        DataSourceTextField urn = new DataSourceTextField(URN, StatisticalResourcesWeb.getConstants().deleteDatasetVersionDataUrn());
        addField(urn);

        DataSourceTextField justification = new DataSourceTextField(JUSTIFICATION, StatisticalResourcesWeb.getConstants().deleteDatasetVersionDataJustification());
        addField(justification);
    }
}
