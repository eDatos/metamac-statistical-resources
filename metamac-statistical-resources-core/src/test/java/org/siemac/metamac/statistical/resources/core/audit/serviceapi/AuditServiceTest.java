package org.siemac.metamac.statistical.resources.core.audit.serviceapi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;

import org.fornax.cartridges.sculptor.framework.accessapi.ConditionalCriteria;
import org.fornax.cartridges.sculptor.framework.domain.PagedResult;
import org.fornax.cartridges.sculptor.framework.domain.PagingParameter;
import org.fornax.cartridges.sculptor.framework.errorhandling.ServiceContext;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.statistical.resources.core.StatisticalResourcesBaseTest;
import org.siemac.metamac.statistical.resources.core.audit.domain.AuditEvent;
import org.siemac.metamac.statistical.resources.core.enume.audit.domain.AuditEventTypeEnum;
import org.siemac.metamac.statistical.resources.core.error.ServiceExceptionParameters;
import org.siemac.metamac.statistical.resources.core.error.ServiceExceptionType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.transaction.TransactionConfiguration;
import org.springframework.transaction.annotation.Transactional;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:spring/statistical-resources/include/dataset-repository-mockito.xml", "classpath:spring/statistical-resources/include/task-mockito.xml",
        "classpath:spring/statistical-resources/include/rest-services-mockito.xml", "classpath:spring/statistical-resources/include/stream-messaging-service-mockito.xml",
        "classpath:spring/statistical-resources/applicationContext-test.xml"})
@TransactionConfiguration(transactionManager = "txManager", defaultRollback = true)
@Transactional
public class AuditServiceTest extends StatisticalResourcesBaseTest implements AuditServiceTestBase {

    private static final String RESOURCE_URN  = "urn:sdmx:org.sdmx.infomodel.datastructure.Dataset=ISTAC:TEST(001.000)";
    private static final String OPERATION_URN = "urn:sdmx:org.sdmx.infomodel.package.Operation=ISTAC:TEST";

    @Autowired
    private AuditService        auditService;

    @Override
    @Test
    public void testCreateAuditEvent() throws Exception {
        ServiceContext ctx = getServiceContextWithoutPrincipal();

        AuditEvent auditEvent = auditService.createAuditEvent(ctx, AuditEventTypeEnum.DATASET_VERSION_DATA_DELETED, RESOURCE_URN, OPERATION_URN, null);

        assertNotNull(auditEvent.getId());
        assertEquals(AuditEventTypeEnum.DATASET_VERSION_DATA_DELETED, auditEvent.getEventType());
        assertEquals(RESOURCE_URN, auditEvent.getResourceUrn());
        assertEquals(OPERATION_URN, auditEvent.getStatisticalOperationUrn());
        assertEquals(ctx.getUserId(), auditEvent.getPrincipal());
        assertNotNull(auditEvent.getEventDate());
        assertNull(auditEvent.getJustification());
    }

    @Test
    public void testCreateAuditEventErrorEventTypeRequired() throws Exception {
        expectedMetamacException(new MetamacException(ServiceExceptionType.PARAMETER_REQUIRED, ServiceExceptionParameters.AUDIT_EVENT_TYPE));
        auditService.createAuditEvent(getServiceContextWithoutPrincipal(), null, RESOURCE_URN, OPERATION_URN, null);
    }

    @Override
    @Test
    public void testFindAuditEventsByCondition() throws Exception {
        ServiceContext ctx = getServiceContextWithoutPrincipal();
        auditService.createAuditEvent(ctx, AuditEventTypeEnum.DATASET_VERSION_DATA_DELETED, RESOURCE_URN, OPERATION_URN, null);

        PagedResult<AuditEvent> auditEvents = auditService.findAuditEventsByCondition(ctx, new ArrayList<ConditionalCriteria>(), PagingParameter.rowAccess(0, Integer.MAX_VALUE, true));

        assertEquals(1, auditEvents.getValues().size());
        assertEquals(RESOURCE_URN, auditEvents.getValues().get(0).getResourceUrn());
    }
}
