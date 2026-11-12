package org.siemac.metamac.statistical.resources.core.audit.criteria.mapper;

import org.siemac.metamac.core.common.criteria.mapper.MetamacCriteria2SculptorCriteria;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;

public interface AuditEventMetamacCriteria2SculptorCriteriaMapper {

    MetamacCriteria2SculptorCriteria<AuditEvent> getAuditEventCriteriaMapper();
}
