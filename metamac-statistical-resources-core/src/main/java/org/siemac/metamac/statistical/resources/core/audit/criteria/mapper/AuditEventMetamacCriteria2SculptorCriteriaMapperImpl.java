package org.siemac.metamac.statistical.resources.core.audit.criteria.mapper;

import org.fornax.cartridges.sculptor.framework.domain.LeafProperty;
import org.fornax.cartridges.sculptor.framework.domain.Property;
import org.siemac.metamac.core.common.constants.CoreCommonConstants;
import org.siemac.metamac.core.common.criteria.MetamacCriteriaPropertyRestriction;
import org.siemac.metamac.core.common.criteria.SculptorPropertyCriteria;
import org.siemac.metamac.core.common.criteria.SculptorPropertyCriteriaBase;
import org.siemac.metamac.core.common.criteria.mapper.MetamacCriteria2SculptorCriteria;
import org.siemac.metamac.core.common.criteria.mapper.MetamacCriteria2SculptorCriteria.CriteriaCallback;
import org.siemac.metamac.core.common.criteria.shared.MetamacCriteriaOrder;
import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEventProperties;
import org.siemac.metamac.statistical.resources.core.common.criteria.enums.StatisticalResourcesCriteriaOrderEnum;
import org.siemac.metamac.statistical.resources.core.common.criteria.enums.StatisticalResourcesCriteriaPropertyEnum;
import org.siemac.metamac.statistical.resources.core.error.ServiceExceptionType;
import org.springframework.stereotype.Component;

@Component
public class AuditEventMetamacCriteria2SculptorCriteriaMapperImpl implements AuditEventMetamacCriteria2SculptorCriteriaMapper {

    private MetamacCriteria2SculptorCriteria<AuditEvent> auditEventCriteriaMapper = null;


    public AuditEventMetamacCriteria2SculptorCriteriaMapperImpl() throws MetamacException {
        auditEventCriteriaMapper = new MetamacCriteria2SculptorCriteria<AuditEvent>(AuditEvent.class, StatisticalResourcesCriteriaOrderEnum.class,
                StatisticalResourcesCriteriaPropertyEnum.class, new AuditEventCriteriaCallback());
    }


    @Override
    public MetamacCriteria2SculptorCriteria<AuditEvent> getAuditEventCriteriaMapper() {
        return auditEventCriteriaMapper;
    }


    private class AuditEventCriteriaCallback implements CriteriaCallback {

        @Override
        public SculptorPropertyCriteriaBase retrieveProperty(MetamacCriteriaPropertyRestriction propertyRestriction) throws MetamacException {
            StatisticalResourcesCriteriaPropertyEnum propertyEnum = StatisticalResourcesCriteriaPropertyEnum.fromValue(propertyRestriction.getPropertyName());
            switch (propertyEnum) {
                case AUDIT_EVENT_TYPE:
                    return new SculptorPropertyCriteria(AuditEventProperties.eventType(), propertyRestriction.getEnumValue(), propertyRestriction.getOperationType());
                case STATISTICAL_OPERATION_URN:
                    return new SculptorPropertyCriteria(AuditEventProperties.statisticalOperationUrn(), propertyRestriction.getStringValue(), propertyRestriction.getOperationType());
                default:
                    throw new MetamacException(ServiceExceptionType.PARAMETER_INCORRECT, propertyRestriction.getPropertyName());
            }
        }

        @Override
        public Property<AuditEvent> retrievePropertyOrder(MetamacCriteriaOrder order) throws MetamacException {
            StatisticalResourcesCriteriaOrderEnum propertyOrderEnum = StatisticalResourcesCriteriaOrderEnum.fromValue(order.getPropertyName());
            switch (propertyOrderEnum) {
                case EVENT_DATE:
                    return buildEventDateProperty();
                default:
                    throw new MetamacException(ServiceExceptionType.PARAMETER_INCORRECT, order.getPropertyName());
            }
        }

        @Override
        public Property<AuditEvent> retrievePropertyOrderDefault() throws MetamacException {
            return buildEventDateProperty();
        }

        private Property<AuditEvent> buildEventDateProperty() {
            return new LeafProperty<AuditEvent>(AuditEventProperties.eventDate().getName(), CoreCommonConstants.CRITERIA_DATETIME_COLUMN_DATETIME, true, AuditEvent.class);
        }
    }
}
