package org.siemac.metamac.statistical.resources.core.audit.mapper;

import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.base.mapper.BaseDo2DtoMapperImpl;
import org.siemac.metamac.statistical.resources.core.dto.audit.AuditEventDto;

@org.springframework.stereotype.Component("auditDo2DtoMapper")
public class AuditDo2DtoMapperImpl extends BaseDo2DtoMapperImpl implements AuditDo2DtoMapper {

    @Override
    public AuditEventDto auditEventDoToDto(AuditEvent source) {
        if (source == null) {
            return null;
        }

        AuditEventDto target = new AuditEventDto();
        target.setId(source.getId());
        target.setVersion(source.getVersion());
        target.setEventType(source.getEventType());
        target.setResourceUrn(source.getResourceUrn());
        target.setStatisticalOperationUrn(source.getStatisticalOperationUrn());
        target.setPrincipal(source.getPrincipal());
        target.setEventDate(source.getEventDate().toDate());
        target.setJustification(internationalStringDoToDto(source.getJustification()));
        return target;
    }
}
