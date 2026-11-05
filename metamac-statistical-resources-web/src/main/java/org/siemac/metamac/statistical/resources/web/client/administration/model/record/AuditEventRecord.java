package org.siemac.metamac.statistical.resources.web.client.administration.model.record;

import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;
import org.siemac.metamac.statistical.resources.web.client.administration.model.ds.AuditEventDS;
import org.siemac.metamac.web.common.client.utils.DateUtils;
import org.siemac.metamac.web.common.client.utils.InternationalStringUtils;

import com.smartgwt.client.widgets.grid.ListGridRecord;

public class AuditEventRecord extends ListGridRecord {

    public AuditEventRecord(AuditEventDto auditEventDto) {
        setAttribute(AuditEventDS.ID, auditEventDto.getId() != null ? auditEventDto.getId().toString() : null);
        setAttribute(AuditEventDS.DATE, DateUtils.getFormattedDateTime(auditEventDto.getEventDate()));
        setAttribute(AuditEventDS.USER, auditEventDto.getPrincipal());
        setAttribute(AuditEventDS.URN, auditEventDto.getResourceUrn());
        setAttribute(AuditEventDS.JUSTIFICATION, InternationalStringUtils.getLocalisedString(auditEventDto.getJustification()));
    }
}
