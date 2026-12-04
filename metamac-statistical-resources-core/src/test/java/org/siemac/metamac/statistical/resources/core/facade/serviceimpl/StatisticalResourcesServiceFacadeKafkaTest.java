package org.siemac.metamac.statistical.resources.core.facade.serviceimpl;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;

import org.apache.avro.specific.SpecificRecordBase;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.siemac.metamac.srm.core.stream.message.AccessTypeEnumAvro;
import org.siemac.metamac.srm.core.stream.message.CodelistAvro;
import org.siemac.metamac.statistical.resources.core.dataset.mapper.KafkaMapper;

import es.gobcan.istac.edatos.dataset.repository.dto.ExternalItemDto;
import es.gobcan.istac.edatos.dataset.repository.service.DatasetRepositoriesServiceFacade;

/**
 * Restricted codelists (e.g. CL_NN) must be discarded before downloading anything from SRM.
 */
@RunWith(MockitoJUnitRunner.class)
public class StatisticalResourcesServiceFacadeKafkaTest {

    @InjectMocks
    private StatisticalResourcesServiceFacadeImpl   facade;

    @Mock
    private KafkaMapper                             kafkaMapper;

    @Mock
    private DatasetRepositoriesServiceFacade        datasetRepositoriesServiceFacade;

    @Test
    public void testProcessSrmResourcesKafkaMessage_restrictedCodelist_isDiscarded() throws Exception {
        CodelistAvro codelist = new CodelistAvro();
        codelist.setAccessType(AccessTypeEnumAvro.RESTRICTED);

        facade.processSrmResourcesKafkaMessage(null, codelist);

        verifyZeroInteractions(kafkaMapper);
        verify(datasetRepositoriesServiceFacade, never()).processSrmResources(any(ExternalItemDto.class));
    }

    @Test
    public void testProcessSrmResourcesKafkaMessage_publicCodelist_isProcessed() throws Exception {
        CodelistAvro codelist = new CodelistAvro();
        codelist.setAccessType(AccessTypeEnumAvro.PUBLIC);

        facade.processSrmResourcesKafkaMessage(null, codelist);

        verify(kafkaMapper).kafkaMessageToRepositoryExternalItemDto(null, (SpecificRecordBase) codelist);
        verify(datasetRepositoriesServiceFacade).processSrmResources(null);
    }
}
