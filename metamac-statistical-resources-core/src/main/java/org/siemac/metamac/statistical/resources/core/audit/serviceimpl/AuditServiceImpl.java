package org.siemac.metamac.statistical.resources.core.audit.serviceimpl;

import java.util.List;

import org.fornax.cartridges.sculptor.framework.accessapi.ConditionalCriteria;
import org.fornax.cartridges.sculptor.framework.domain.PagedResult;
import org.fornax.cartridges.sculptor.framework.domain.PagingParameter;
import org.fornax.cartridges.sculptor.framework.errorhandling.ServiceContext;
import org.joda.time.DateTime;
import org.siemac.metamac.core.common.criteria.utils.CriteriaUtils;
import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.audit.serviceapi.validators.AuditServiceInvocationValidator;
import org.siemac.metamac.statistical.resources.core.common.domain.InternationalString;
import org.siemac.metamac.statistical.resources.core.enume.audit.domain.AuditEventTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("auditService")
public class AuditServiceImpl extends AuditServiceImplBase {

    @Autowired
    private AuditServiceInvocationValidator auditServiceInvocationValidator;

    @Override
    public AuditEvent createAuditEvent(ServiceContext ctx, AuditEventTypeEnum eventType, String resourceUrn, String statisticalOperationUrn, InternationalString justification) throws MetamacException {
        auditServiceInvocationValidator.checkCreateAuditEvent(ctx, eventType, resourceUrn, statisticalOperationUrn, justification);

        AuditEvent auditEvent = new AuditEvent();
        auditEvent.setEventType(eventType);
        auditEvent.setResourceUrn(resourceUrn);
        auditEvent.setStatisticalOperationUrn(statisticalOperationUrn);
        auditEvent.setPrincipal(ctx.getUserId());
        auditEvent.setEventDate(new DateTime());
        auditEvent.setJustification(justification);
        return getAuditEventRepository().save(auditEvent);
    }

    @Override
    public PagedResult<AuditEvent> findAuditEventsByCondition(ServiceContext ctx, List<ConditionalCriteria> conditions, PagingParameter pagingParameter) throws MetamacException {
        auditServiceInvocationValidator.checkFindAuditEventsByCondition(ctx, conditions, pagingParameter);

        conditions = CriteriaUtils.initConditions(conditions, AuditEvent.class);
        pagingParameter = CriteriaUtils.initPagingParameter(pagingParameter);

        return getAuditEventRepository().findByCondition(conditions, pagingParameter);
    }
}
