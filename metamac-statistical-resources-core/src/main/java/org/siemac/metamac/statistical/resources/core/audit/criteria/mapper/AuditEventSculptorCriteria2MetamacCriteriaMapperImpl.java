package org.siemac.metamac.statistical.resources.core.audit.criteria.mapper;

import java.util.ArrayList;

import org.fornax.cartridges.sculptor.framework.domain.PagedResult;
import org.siemac.metamac.core.common.criteria.MetamacCriteriaResult;
import org.siemac.metamac.core.common.criteria.mapper.SculptorCriteria2MetamacCriteria;
import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.audit.mapper.AuditDo2DtoMapper;
import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AuditEventSculptorCriteria2MetamacCriteriaMapperImpl implements AuditEventSculptorCriteria2MetamacCriteriaMapper {

    @Autowired
    private AuditDo2DtoMapper do2DtoMapper;

    @Override
    public MetamacCriteriaResult<AuditEventDto> pageResultToMetamacCriteriaResultAuditEvent(PagedResult<AuditEvent> source, Integer pageSize) throws MetamacException {
        MetamacCriteriaResult<AuditEventDto> target = new MetamacCriteriaResult<AuditEventDto>();
        target.setPaginatorResult(SculptorCriteria2MetamacCriteria.sculptorResultToMetamacCriteriaResult(source, pageSize));
        if (source.getValues() != null) {
            target.setResults(new ArrayList<AuditEventDto>());
            for (AuditEvent item : source.getValues()) {
                target.getResults().add(do2DtoMapper.auditEventDoToDto(item));
            }
        }
        return target;
    }
}
