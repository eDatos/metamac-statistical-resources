package org.siemac.metamac.statistical.resources.core.audit.criteria.mapper;

import org.fornax.cartridges.sculptor.framework.domain.PagedResult;
import org.siemac.metamac.core.common.criteria.MetamacCriteriaResult;
import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;

public interface AuditEventSculptorCriteria2MetamacCriteriaMapper {

    public MetamacCriteriaResult<AuditEventDto> pageResultToMetamacCriteriaResultAuditEvent(PagedResult<AuditEvent> source, Integer pageSize) throws MetamacException;

}
