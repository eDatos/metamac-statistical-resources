package org.siemac.metamac.statistical.resources.web.shared.administration;

import java.util.List;

import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;
import org.siemac.metamac.statistical.resources.core.enume.audit.domain.AuditEventTypeEnum;

import com.gwtplatform.dispatch.annotation.GenDispatch;
import com.gwtplatform.dispatch.annotation.In;
import com.gwtplatform.dispatch.annotation.Out;

@GenDispatch(isSecure = false)
public class GetAuditEvents {

    @In(1)
    int                       firstResult;

    @In(2)
    int                       maxResults;

    @In(3)
    AuditEventTypeEnum        eventType;

    @In(4)
    String                    statisticalOperationUrn;

    @Out(1)
    List<AuditEventDto> auditEventDtos;

    @Out(2)
    Integer                   firstResultOut;

    @Out(3)
    Integer                   totalResults;
}
