package org.siemac.metamac.statistical_resources.rest.external.v1_0.service;

import static org.siemac.metamac.core.common.util.rest.RequestUtil.containsField;
import static org.siemac.metamac.rest.exception.utils.RestExceptionUtils.checkParameterNotWildcardAll;
import static org.siemac.metamac.statistical_resources.rest.common.service.utils.StatisticalResourcesRestApiCommonUtils.parseDimensionExpression;
import static org.siemac.metamac.statistical_resources.rest.common.service.utils.StatisticalResourcesRestApiCommonUtils.parseFieldsStatisticalResources;
import static org.siemac.metamac.statistical_resources.rest.common.service.utils.StatisticalResourcesRestApiCommonUtils.parseFieldsStatisticalResourcesListEndpoints;
import static org.siemac.metamac.statistical_resources.rest.common.service.utils.StatisticalResourcesRestImplCommonUtils.manageException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.fornax.cartridges.sculptor.framework.domain.PagedResult;
import org.siemac.metamac.core.common.exception.MetamacException;
import org.siemac.metamac.rest.api.constants.RestApiConstants;
import org.siemac.metamac.rest.common.annotation.CacheableMethod;
import org.siemac.metamac.rest.exception.RestCommonServiceExceptionType;
import org.siemac.metamac.rest.exception.RestException;
import org.siemac.metamac.rest.exception.utils.RestExceptionUtils;
import org.siemac.metamac.rest.search.criteria.SculptorCriteria;
import org.siemac.metamac.rest.utils.RestCommonUtil;
import org.siemac.metamac.rest.statistical_resources.v1_0.domain.Collection;
import org.siemac.metamac.rest.statistical_resources.v1_0.domain.Dataset;
import org.siemac.metamac.rest.statistical_resources.v1_0.domain.JsonStatData;
import org.siemac.metamac.rest.statistical_resources.v1_0.domain.Multidataset;
import org.siemac.metamac.rest.statistical_resources.v1_0.domain.Query;
import org.siemac.metamac.rest.statistical_resources_external.v1_0.domain.DimensionFilters;
import org.siemac.metamac.rest.statistical_resources_external.v1_0.domain.Exportation;
import org.siemac.metamac.rest.structural_resources.v1_0.domain.CodeResource;
import org.siemac.metamac.rest.structural_resources.v1_0.domain.Codes;
import org.siemac.metamac.rest.structural_resources.v1_0.domain.VariableElementResource;
import org.siemac.metamac.srm.rest.common.SrmRestConstants;
import org.siemac.metamac.statistical.resources.core.common.domain.DimensionsFilter;
import org.siemac.metamac.statistical.resources.core.common.domain.ExternalItem;
import org.siemac.metamac.statistical.resources.core.conf.StatisticalResourcesConfiguration;
import org.siemac.metamac.statistical.resources.core.dataset.domain.DatasetVersion;
import org.siemac.metamac.statistical.resources.core.dataset.domain.DatasetVersionProperties;
import org.siemac.metamac.statistical.resources.core.dataset.domain.DatasetVersionRepository;
import org.siemac.metamac.statistical.resources.core.enume.domain.StatisticalResourceTypeEnum;
import org.siemac.metamac.statistical.resources.core.error.ServiceExceptionType;
import org.siemac.metamac.statistical.resources.core.geocache.domain.GeoCacheByRelatedResource;
import org.siemac.metamac.statistical.resources.core.geocache.domain.GeoCacheResource;
import org.siemac.metamac.statistical.resources.core.multidataset.domain.MultidatasetVersion;
import org.siemac.metamac.statistical.resources.core.multidataset.domain.MultidatasetVersionProperties;
import org.siemac.metamac.statistical.resources.core.publication.domain.PublicationVersion;
import org.siemac.metamac.statistical.resources.core.publication.domain.PublicationVersionProperties;
import org.siemac.metamac.statistical.resources.core.query.domain.QueryVersion;
import org.siemac.metamac.statistical.resources.core.query.domain.QueryVersionProperties;
import org.siemac.metamac.statistical_resources.rest.common.StatisticalResourcesRestConstants;
import org.siemac.metamac.statistical_resources.rest.common.impl.export.ExportResourceAccessToPlainText;
import org.siemac.metamac.statistical_resources.rest.common.impl.export.ResourceAccess;
import org.siemac.metamac.statistical_resources.rest.common.impl.export.enume.ResourcesFormat;
import org.siemac.metamac.statistical_resources.rest.common.v1_0.domain.Collections;
import org.siemac.metamac.statistical_resources.rest.common.v1_0.domain.Datasets;
import org.siemac.metamac.statistical_resources.rest.common.v1_0.domain.Multidatasets;
import org.siemac.metamac.statistical_resources.rest.common.v1_0.domain.Queries;
import org.siemac.metamac.statistical_resources.rest.common.v1_0.domain.Resources;
import org.siemac.metamac.statistical_resources.rest.external.StatisticalResourcesRestExternalConstants;
import org.siemac.metamac.statistical_resources.rest.external.exception.RestServiceExceptionType;
import org.siemac.metamac.statistical_resources.rest.external.invocation.SrmRestExternalFacade;
import org.siemac.metamac.statistical_resources.rest.external.service.StatisticalResourcesRestExternalCommonService;
import org.siemac.metamac.statistical_resources.rest.external.service.utils.DsdExternalProcessor.DsdDimension;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.domain.DsdProcessorResult;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.base.CommonDo2RestMapperV10;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.collection.CollectionsDo2RestMapperV10;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.collection.CollectionsRest2DoMapper;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.dataset.DatasetsDo2RestMapperV10;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.dataset.DatasetsRest2DoMapper;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.multidataset.MultidatasetsDo2RestMapperV10;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.multidataset.MultidatasetsRest2DoMapper;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.query.QueriesDo2RestMapperV10;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.query.QueriesRest2DoMapper;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.resources.ResourcesDo2RestMapperV10;
import org.siemac.metamac.statistical_resources.rest.external.v1_0.mapper.resources.ResourcesRest2DoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.gobcan.istac.edatos.dataset.repository.dto.TabularDataDto;
import es.gobcan.istac.edatos.dataset.repository.service.DatasetRepositoriesServiceFacade;

@Service("statisticalResourcesRestExternalFacadeV10")
public class StatisticalResourcesRestExternalFacadeV10Impl implements StatisticalResourcesV1_0 {

    private static final Logger                           logger   = LoggerFactory.getLogger(StatisticalResourcesRestExternalFacadeV10Impl.class);

    public static final String                            OPERATOR = "=";
    @Autowired
    private StatisticalResourcesRestExternalCommonService commonService;

    @Autowired
    private DatasetRepositoriesServiceFacade              datasetRepositoriesServiceFacade;

    @Autowired
    private DatasetsDo2RestMapperV10                      datasetsDo2RestMapper;

    @Autowired
    private DatasetsRest2DoMapper                         datasetsRest2DoMapper;

    @Autowired
    private CollectionsDo2RestMapperV10                   collectionsDo2RestMapper;

    @Autowired
    private CollectionsRest2DoMapper                      collectionsRest2DoMapper;

    @Autowired
    private QueriesDo2RestMapperV10                       queriesDo2RestMapper;

    @Autowired
    private QueriesRest2DoMapper                          queriesRest2DoMapper;

    @Autowired
    private MultidatasetsDo2RestMapperV10                 multidatasetsDo2RestMapper;

    @Autowired
    private MultidatasetsRest2DoMapper                    multidatasetsRest2DoMapper;

    @Autowired
    private StatisticalResourcesConfiguration             configurationService;

    @Autowired
    private ResourcesRest2DoMapper                        resourcesRest2DoMapper;

    @Autowired
    private ResourcesDo2RestMapperV10                     resourcesDo2RestMapper;

    @Autowired
    private DatasetVersionRepository                      datasetVersionRepository;

    @Autowired
    private CommonDo2RestMapperV10                        commonDo2RestMapper;

    @Autowired
    private SrmRestExternalFacade                         srmRestExternalFacade;

    @Override
    public Datasets findDatasets(String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findDatasetsCommon(null, null, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Datasets findDatasets(String agencyID, String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        checkParameterNotWildcardAll(StatisticalResourcesRestExternalConstants.PARAMETER_AGENCY_ID, agencyID);
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findDatasetsCommon(agencyID, null, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Datasets findDatasets(String agencyID, String resourceID, String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        checkParameterNotWildcardAll(StatisticalResourcesRestExternalConstants.PARAMETER_RESOURCE_ID, resourceID);
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findDatasetsCommon(agencyID, resourceID, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    @CacheableMethod(DatasetVersion.class)
    public Dataset retrieveDataset(String agencyID, String resourceID, String version, List<String> lang, String fields, String dim, String representation, String granularity) {
        try {
            DatasetVersion datasetVersion = commonService.retrieveDatasetVersion(agencyID, resourceID, version);
            Map<String, List<String>> dimensions = parseDimensionExpression(dim, representation);
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            return datasetsDo2RestMapper.toDataset(datasetVersion, dimensions, selectedLanguages, parsedFields, granularity);
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    @Override
    @CacheableMethod(DatasetVersion.class)
    public JsonStatData retrieveDatasetJsonStat(Exportation exportationBody, String agencyID, String resourceID, String version, List<String> lang, String fields, String granularity) {

        try {
            DatasetVersion datasetVersion = commonService.retrieveDatasetVersion(agencyID, resourceID, version);
            String selectedLanguage = languagesRequestedToEffectiveLanguageForJsonStat(datasetVersion, lang);

            // Parse body for dimensions
            String dimensionSelection = toStatisticalResourcesApiRepresentationParameter(exportationBody);

            Map<String, List<String>> dimensions = parseDimensionExpression(dimensionSelection, exportationBody.toString());

            Set<String> parsedFields = parseFieldsStatisticalResources(fields);

            return datasetsDo2RestMapper.toJsonStatDataset(datasetVersion, dimensions, selectedLanguage, parsedFields, granularity);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    @CacheableMethod(DatasetVersion.class)
    public JsonStatData retrieveDatasetJsonStat(String agencyID, String resourceID, String version, List<String> lang, String fields, String dim, String representation, String granularity) {
        try {
            DatasetVersion datasetVersion = commonService.retrieveDatasetVersion(agencyID, resourceID, version);
            Map<String, List<String>> dimensions = parseDimensionExpression(dim, representation);
            String selectedLanguage = languagesRequestedToEffectiveLanguageForJsonStat(datasetVersion, lang);
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            return datasetsDo2RestMapper.toJsonStatDataset(datasetVersion, dimensions, selectedLanguage, parsedFields, granularity);
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    @Override
    @CacheableMethod(DatasetVersion.class)
    public Response retrieveDatasetTSV(String agencyID, String resourceID, String version, List<String> lang, String fields, String dim, String representation, String granularity,
            boolean isTransposed) {
        return retrieveResourcePlainText(StatisticalResourceTypeEnum.DATASET, agencyID, resourceID, version, lang, fields, dim, representation, ResourcesFormat.TSV, granularity, isTransposed);
    }

    @Override
    @CacheableMethod(DatasetVersion.class)
    public Response retrieveDatasetCSV(String agencyID, String resourceID, String version, List<String> lang, String fields, String dim, String representation, String granularity) {
        return retrieveResourcePlainText(StatisticalResourceTypeEnum.DATASET, agencyID, resourceID, version, lang, fields, dim, representation, ResourcesFormat.CSV, granularity, false);
    }

    @Override
    @CacheableMethod(DatasetVersion.class)
    public Response retrieveDatasetXLSX(String agencyID, String resourceID, String version, List<String> lang, String fields, String dim, String representation, String granularity) {
        return retrieveResourcePlainText(StatisticalResourceTypeEnum.DATASET, agencyID, resourceID, version, lang, fields, dim, representation, ResourcesFormat.XLSX, granularity, false);
    }

    private Response retrieveResourcePlainText(StatisticalResourceTypeEnum resourceType, String agencyID, String resourceID, String version, List<String> lang, String fields, String dim,
            String representation, ResourcesFormat format, String granularity, boolean isTransposed) {
        try {
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            checkParameterData(parsedFields, StatisticalResourcesRestConstants.FIELD_EXCLUDE_DATA);
            checkParameterData(parsedFields, StatisticalResourcesRestConstants.FIELD_EXCLUDE_METADATA);
            Map<String, List<String>> dimensions = parseDimensionExpression(dim, representation);

            ResourceAccess resourceAccess = null;
            String filename = null;
            switch (resourceType) {
                case DATASET:
                    filename = resourceType.toString().toLowerCase() + "-" + agencyID + "_" + resourceID + "_" + version;
                    if (isTransposed) {
                        DatasetVersion datasetVersion = commonService.retrieveDatasetVersion(agencyID, resourceID, version);
                        Map<String, List<String>> effectiveDimensions = datasetsDo2RestMapper.calculateEffectiveDimensionValuesToDataset(dimensions, datasetVersion);
                        TabularDataDto tabularDataDto = getTransposedObservationsExtendedByDimensions(datasetVersion, effectiveDimensions);
                        DsdProcessorResult dsdProcessorResult = commonDo2RestMapper.processDataStructure(datasetVersion.getRelatedDsd().getUrn());
                        Map<String, List<String>> granularities = commonDo2RestMapper.parseParamExpression(granularity);
                        DimensionsFilter dimensionsFilter = commonDo2RestMapper.getDimensionsFilter(granularities, dsdProcessorResult);
                        DsdDimension geographicalDimension = getGeographicalDimension(dimensionsFilter, dsdProcessorResult);
                        List<String> geographicCodes = getGeographicalCodes(geographicalDimension, dimensionsFilter.getGeographicDimensionValuesIds());
                        return ExportResourceAccessToPlainText.buildResponseExportTabularDataToPlainText(tabularDataDto, dimensionsFilter, geographicCodes, filename, format);
                    }
                    resourceAccess = buildResourceAccessForDataset(agencyID, resourceID, version, lang, parsedFields, dimensions, granularity);
                    break;
                case QUERY:
                    resourceAccess = buildResourceAccessForQuery(agencyID, resourceID, lang, parsedFields, dimensions, granularity);
                    filename = resourceType.toString().toLowerCase() + "-" + agencyID + "_" + resourceID;
                    break;
                default:
                    logger.error("RelatedResource unsupported: " + resourceType);
                    org.siemac.metamac.rest.common.v1_0.domain.Exception exception = RestExceptionUtils.getException(RestServiceExceptionType.UNKNOWN);
                    throw new RestException(exception, Status.INTERNAL_SERVER_ERROR);
            }

            ExportResourceAccessToPlainText.checkMaxRowsInXlsxFormat(resourceAccess, format, configurationService.retrieveMaxXlsxRows());
            return ExportResourceAccessToPlainText.buildResponseExportResourceAccessToPlainText(resourceAccess, filename, format);
        } catch (Exception e) {
            throw manageExceptionResponse(e);
        }
    }

    private DsdDimension getGeographicalDimension(DimensionsFilter dimensionsFilter, DsdProcessorResult dsdProcessorResult) {
        if (dimensionsFilter.getGeographicDimensionId() == null) {
            return null;
        }
        for (DsdDimension source : dsdProcessorResult.getDimensions()) {
            if (dimensionsFilter.getGeographicDimensionId().equals(source.getComponentId())) {
                return source;
            }
        }
        return null;
    }

    private List<String> getGeographicalCodes(DsdDimension source, List<String> geographicGranularities) {
        List<String> geographicCodes = new ArrayList<>();
        if (source != null) {
            Codes codes = srmRestExternalFacade.retrieveCodesByCodelistUrn(source.getCodelistRepresentationUrn(), null, null,
                    SrmRestConstants.FIELD_INCLUDE_OPENNES + RestApiConstants.COMMA + SrmRestConstants.FIELD_INCLUDE_ORDER + RestApiConstants.COMMA + SrmRestConstants.FIELD_INCLUDE_VARIABLE_ELEMENT);
            for (CodeResource code : codes.getCodes()) {
                if (code.getVariableElement() != null && code.getVariableElement() instanceof VariableElementResource
                        && geographicGranularities.contains(((VariableElementResource) code.getVariableElement()).getGeographicalGranularity().getId())) {
                    geographicCodes.add(code.getId());
                }
            }
        }
        return geographicCodes;
    }

    private ResourceAccess buildResourceAccessForDataset(String agencyID, String resourceID, String version, List<String> lang, Set<String> fields, Map<String, List<String>> dimensions,
            String granularity) throws Exception {

        DatasetVersion datasetVersion = commonService.retrieveDatasetVersion(agencyID, resourceID, version);
        List<String> selectedLanguages = languagesRequestedToEffectiveLanguages(datasetVersion.getSiemacMetadataStatisticalResource().getLanguages(), lang);
        Dataset dataset = datasetsDo2RestMapper.toDataset(datasetVersion, dimensions, selectedLanguages, fields, granularity);
        return ExportResourceAccessToPlainText.buildResourceAccess(dataset, selectedLanguages);
    }

    private TabularDataDto getTransposedObservationsExtendedByDimensions(DatasetVersion datasetVersion, Map<String, List<String>> dimensions) throws Exception {

        // The data may have been deleted while the metadata is kept
        if (datasetVersion.getDatasetRepositoryId() == null) {
            throw new MetamacException(ServiceExceptionType.DATASET_NO_DATA, datasetVersion.getSiemacMetadataStatisticalResource().getUrn());
        }

        List<String> dimensionsNames = new ArrayList<>();
        String dimensionName = commonDo2RestMapper.getMeasureDimensionName(datasetVersion.getRelatedDsd().getUrn());
        if (StringUtils.isBlank(dimensionName)) {
            throw new IllegalArgumentException("The dataset has no measure dimension, the tsv cannot be exported in this format. " + datasetVersion.getSiemacMetadataStatisticalResource().getCode()
                    + " " + datasetVersion.getSiemacMetadataStatisticalResource().getVersionLogic());
        }
        dimensionsNames.add(dimensionName);
        Map<String, List<String>> dimensionSelected = commonDo2RestMapper.buildDimensionsSelectedWithValues(datasetVersion, dimensions, dimensionsNames);
        Map<String, List<String>> dimensionSelectedDataset = datasetsDo2RestMapper.calculateEffectiveDimensionValuesToDataset(dimensions, datasetVersion);
        TabularDataDto transposedObservationsExtendedByDimensions = datasetRepositoriesServiceFacade.findTransposedObservationsExtendedByDimensions(datasetVersion.getDatasetRepositoryId(),
                dimensionSelectedDataset, dimensionName, dimensionSelected.get(dimensionName));
        return transposedObservationsExtendedByDimensions;
    }

    private ResourceAccess buildResourceAccessForQuery(String agencyID, String resourceID, List<String> lang, Set<String> fields, Map<String, List<String>> dimensions, String granularity)
            throws Exception {

        QueryVersion queryVersion = commonService.retrieveQueryVersion(agencyID, resourceID);
        boolean includeMetadata = !containsField(fields, StatisticalResourcesRestConstants.FIELD_EXCLUDE_METADATA);
        boolean includeData = !containsField(fields, StatisticalResourcesRestConstants.FIELD_EXCLUDE_DATA);
        boolean includeKeywords = containsField(fields, StatisticalResourcesRestConstants.FIELD_INCLUDE_KEYWORDS);
        DatasetVersion relatedDataset = null;
        List<ExternalItem> sourceLanguages = null;

        // If all of this conditions are false, we won't need to recover relatedDataset or sourceLanguages
        if (includeMetadata || includeData || includeKeywords || CollectionUtils.isEmpty(lang)) {
            relatedDataset = getQueryRelatedDatasetVersionEffective(queryVersion);
            sourceLanguages = relatedDataset.getSiemacMetadataStatisticalResource().getLanguages();
        }

        List<String> selectedLanguages = languagesRequestedToEffectiveLanguages(sourceLanguages, lang);
        Query query = queriesDo2RestMapper.toQuery(queryVersion, relatedDataset, dimensions, selectedLanguages, fields, granularity);
        return ExportResourceAccessToPlainText.buildResourceAccess(query, selectedLanguages);
    }

    /*
     * @see org.siemac.metamac.statistical_resources.rest.internal.v1_0.service.StatisticalResourcesRestInternalFacadeV10Impl.getQueryRelatedDatasetVersionEffective(QueryVersion)
     */
    public DatasetVersion getQueryRelatedDatasetVersionEffective(QueryVersion source) throws MetamacException {
        if (source.getFixedDatasetVersion() != null) {
            return source.getFixedDatasetVersion();
        } else {
            return datasetVersionRepository.retrieveLastPublishedVersion(source.getDataset().getIdentifiableStatisticalResource().getUrn());
        }
    }

    @Override
    @CacheableMethod(QueryVersion.class)
    public Response retrieveQueryTSV(String agencyID, String resourceID, List<String> lang, String fields, String dim, String representation, String granularity) {
        return retrieveResourcePlainText(StatisticalResourceTypeEnum.QUERY, agencyID, resourceID, null, lang, fields, dim, representation, ResourcesFormat.TSV, granularity, false);
    }

    @Override
    @CacheableMethod(QueryVersion.class)
    public Response retrieveQueryCSV(String agencyID, String resourceID, List<String> lang, String fields, String dim, String representation, String granularity) {
        return retrieveResourcePlainText(StatisticalResourceTypeEnum.QUERY, agencyID, resourceID, null, lang, fields, dim, representation, ResourcesFormat.CSV, granularity, false);
    }

    @Override
    @CacheableMethod(QueryVersion.class)
    public Response retrieveQueryXLSX(String agencyID, String resourceID, List<String> lang, String fields, String dim, String representation, String granularity) {
        return retrieveResourcePlainText(StatisticalResourceTypeEnum.QUERY, agencyID, resourceID, null, lang, fields, dim, representation, ResourcesFormat.XLSX, granularity, false);
    }

    private static String toStatisticalResourcesApiRepresentationParameter(Exportation exportationBody) {
        if (exportationBody == null) {
            return null;
        }
        org.siemac.metamac.rest.statistical_resources_external.v1_0.domain.Selection datasetSelection = exportationBody.getSelection();
        if (datasetSelection == null || datasetSelection.getDimensions() == null || datasetSelection.getDimensions().getDimensions() == null) {
            return null;
        }
        List<org.siemac.metamac.rest.statistical_resources_external.v1_0.domain.SelectionDimension> dimensions = datasetSelection.getDimensions().getDimensions();

        StringBuilder sb = new StringBuilder();
        for (org.siemac.metamac.rest.statistical_resources_external.v1_0.domain.SelectionDimension dimension : dimensions) {
            sb.append(dimension.getDimensionId());
            sb.append("[");

            if (dimension.getDimensionFilters() != null) {
                DimensionFilters dimensionFilters = dimension.getDimensionFilters();
                if (dimensionFilters.getAfter() != null) {
                    sb.append("~after=").append(dimensionFilters.getAfter()).append("|");
                }
                if (dimensionFilters.getLast() != null) {
                    sb.append("~last=").append(dimensionFilters.getLast()).append("|");
                }
                if (dimensionFilters.getRange() != null) {
                    sb.append("~range=").append(dimensionFilters.getRange().getStart()).append(";").append(dimensionFilters.getRange().getEnd()).append("|");
                }
            }
            if (dimension.getDimensionValues() != null && dimension.getDimensionValues().getDimensionValues() != null && dimension.getDimensionValues().getDimensionValues().size() > 0) {
                sb.append(StringUtils.join(dimension.getDimensionValues().getDimensionValues(), "|"));
            }
            if ('|' == sb.charAt(sb.length() - 1)) {
                sb.deleteCharAt(sb.length() - 1); // delete last |
            }

            sb.append("]");
            sb.append(":");
        }
        if (':' == sb.charAt(sb.length() - 1)) {
            sb.deleteCharAt(sb.length() - 1); // delete last :
        }

        return sb.toString();
    }

    @Override
    public Collections findCollections(String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findCollectionsCommon(null, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Collections findCollections(String agencyID, String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        checkParameterNotWildcardAll(StatisticalResourcesRestExternalConstants.PARAMETER_AGENCY_ID, agencyID);
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findCollectionsCommon(agencyID, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Collection retrieveCollection(String agencyID, String resourceID, List<String> lang, String fields) {
        try {
            PublicationVersion publicationVersion = commonService.retrievePublicationVersion(agencyID, resourceID);
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            Collection collection = collectionsDo2RestMapper.toCollection(publicationVersion, selectedLanguages, parsedFields);
            return collection;
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    @Override
    public Queries findQueries(String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findQueriesCommon(null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Queries findQueries(String agencyID, String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findQueriesCommon(agencyID, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    @CacheableMethod(QueryVersion.class)
    public Query retrieveQuery(String agencyID, String resourceID, List<String> lang, String fields, String dim, String representation, String granularity) {
        try {
            QueryVersion queryVersion = commonService.retrieveQueryVersion(agencyID, resourceID);
            Map<String, List<String>> dimensions = parseDimensionExpression(dim, representation);
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            boolean includeMetadata = !containsField(parsedFields, StatisticalResourcesRestConstants.FIELD_EXCLUDE_METADATA);
            boolean includeData = !containsField(parsedFields, StatisticalResourcesRestConstants.FIELD_EXCLUDE_DATA);
            boolean includeKeywords = containsField(parsedFields, StatisticalResourcesRestConstants.FIELD_INCLUDE_KEYWORDS);
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            DatasetVersion relatedDataset = null;

            if (includeMetadata || includeData || includeKeywords) {
                relatedDataset = getQueryRelatedDatasetVersionEffective(queryVersion);
            }

            Query query = queriesDo2RestMapper.toQuery(queryVersion, relatedDataset, dimensions, selectedLanguages, parsedFields, granularity);
            return query;
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    @Override
    @CacheableMethod(QueryVersion.class)
    public JsonStatData retrieveJsonStatQuery(String agencyID, String resourceID, List<String> lang, String fields, String dim, String representation, String granularity) {
        try {
            QueryVersion queryVersion = commonService.retrieveQueryVersion(agencyID, resourceID);
            Map<String, List<String>> dimensions = parseDimensionExpression(dim, representation);
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            DatasetVersion datasetVersion = getQueryRelatedDatasetVersionEffective(queryVersion);
            String selectedLanguage = languagesRequestedToEffectiveLanguageForJsonStat(datasetVersion, lang);
            return queriesDo2RestMapper.toJsonStatQuery(queryVersion, datasetVersion, dimensions, selectedLanguage, parsedFields, granularity);
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    @Override
    public Multidatasets findMultidatasets(String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findMultidatasetsCommon(null, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Multidatasets findMultidatasets(String agencyID, String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        checkParameterNotWildcardAll(StatisticalResourcesRestExternalConstants.PARAMETER_AGENCY_ID, agencyID);
        Set<String> parsedFields = parseFieldsStatisticalResourcesListEndpoints(fields);
        return findMultidatasetsCommon(agencyID, null, query, orderBy, limit, offset, lang, parsedFields);
    }

    @Override
    public Multidataset retrieveMultidataset(String agencyID, String resourceID, List<String> lang, String fields) {
        try {
            MultidatasetVersion multidatasetVersion = commonService.retrieveMultidatasetVersion(agencyID, resourceID);
            Set<String> parsedFields = parseFieldsStatisticalResources(fields);
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            Multidataset multidataset = multidatasetsDo2RestMapper.toMultidataset(multidatasetVersion, selectedLanguages, parsedFields);
            return multidataset;
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    @Override
    public Resources findResources(String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        return findRelatedResourcesCommon(query, orderBy, limit, offset, lang, fields);
    }

    private Resources findRelatedResourcesCommon(String query, String orderBy, String limit, String offset, List<String> lang, String fields) {
        try {

            Set<String> parsedFields = parseFieldsStatisticalResources(fields);

            List<String> complexResourcesUrn = findComplexRelatedResourcesCommon(query, orderBy, limit, offset);
            SculptorCriteria sculptorCriteriaCacheByRelatedResources = resourcesRest2DoMapper.getGeoCacheByRelatedResourceCriteriaMapper(complexResourcesUrn).restCriteriaToSculptorCriteria(query,
                    orderBy, limit, offset, true);
            // Find
            PagedResult<GeoCacheByRelatedResource> entitiesPagedResult = commonService.findRelatedGeoResources(sculptorCriteriaCacheByRelatedResources.getConditions(),
                    sculptorCriteriaCacheByRelatedResources.getPagingParameter(), StatisticalResourceTypeEnum.COLLECTION);

            List<String> cacheResourcesUrn = retrieveUrnResources(query, parsedFields, complexResourcesUrn);

            // Transform
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            return resourcesDo2RestMapper.toResources(entitiesPagedResult, query, orderBy, sculptorCriteriaCacheByRelatedResources.getLimit(), cacheResourcesUrn, selectedLanguages, parsedFields);
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    private List<String> findComplexRelatedResourcesCommon(String query, String orderBy, String limit, String offset) {
        try {

            List<String> complexResourcesUrn = new ArrayList<>();
            SculptorCriteria sculptorCriteriaCacheByRelatedResources = resourcesRest2DoMapper.getGeoCacheByRelatedResourceCriteriaMapper(new ArrayList<>()).restCriteriaToSculptorCriteria(query, null,
                    null, null, true);
            // Find
            PagedResult<GeoCacheByRelatedResource> complexResources = commonService.findRelatedGeoResources(sculptorCriteriaCacheByRelatedResources.getConditions(),
                    sculptorCriteriaCacheByRelatedResources.getPagingParameter(), StatisticalResourceTypeEnum.MULTIDATASET);

            for (GeoCacheByRelatedResource complexResource : complexResources.getValues()) {
                complexResourcesUrn.add(complexResource.getUrn());
            }

            return complexResourcesUrn;

        } catch (Exception e) {
            throw manageException(e);
        }
    }

    private List<String> retrieveUrnResources(String query, Set<String> parsedFields, List<String> complexResourcesUrn) {
        List<String> cacheResourcesUrn = new ArrayList<>();
        if (parsedFields.contains(StatisticalResourcesRestConstants.FIELD_EXCLUDE_RELATED_RESOURCES_WITHOUT_SELECTED_CRITERIA)) {
            SculptorCriteria sculptorCriteriaCacheResources = resourcesRest2DoMapper.getResourcesCriteriaMapper().restCriteriaToSculptorCriteria(query, null, null, null);
            List<GeoCacheResource> cacheResourcesResult = commonService.findResources(sculptorCriteriaCacheResources.getConditions());

            for (GeoCacheResource geoCacheResource : cacheResourcesResult) {
                cacheResourcesUrn.add(geoCacheResource.getUrn());
            }

            cacheResourcesUrn.addAll(complexResourcesUrn);

        }

        return cacheResourcesUrn;
    }

    private Datasets findDatasetsCommon(String agencyID, String resourceID, String version, String query, String orderBy, String limit, String offset, List<String> lang, Set<String> parsedFields) {
        try {
            SculptorCriteria sculptorCriteria = datasetsRest2DoMapper.getDatasetCriteriaMapper().restCriteriaToSculptorCriteria(query, orderBy, limit, offset);

            // Add condition for specific or default locale
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            sculptorCriteria.setOrderByCaseCondition(DatasetVersion.class, DatasetVersionProperties.siemacMetadataStatisticalResource().title().texts().locale(), selectedLanguages, OPERATOR, orderBy);

            // Find
            PagedResult<DatasetVersion> entitiesPagedResult = commonService.findDatasetVersions(agencyID, resourceID, version, sculptorCriteria.getConditions(), sculptorCriteria.getPagingParameter());

            // Transform
            return datasetsDo2RestMapper.toDatasets(entitiesPagedResult, agencyID, resourceID, query, orderBy, sculptorCriteria.getLimit(), selectedLanguages, parsedFields);
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    private Collections findCollectionsCommon(String agencyID, String resourceID, String query, String orderBy, String limit, String offset, List<String> lang, Set<String> parsedFields) {
        try {
            SculptorCriteria sculptorCriteria = collectionsRest2DoMapper.getCollectionCriteriaMapper().restCriteriaToSculptorCriteria(query, orderBy, limit, offset);

            // Add condition for specific or default locale
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            sculptorCriteria.setOrderByCaseCondition(PublicationVersion.class, PublicationVersionProperties.siemacMetadataStatisticalResource().title().texts().locale(), selectedLanguages, OPERATOR,
                    orderBy);

            // Find
            PagedResult<PublicationVersion> entitiesPagedResult = commonService.findPublicationVersions(agencyID, sculptorCriteria.getConditions(), sculptorCriteria.getPagingParameter());

            // Transform
            return collectionsDo2RestMapper.toCollections(entitiesPagedResult, agencyID, resourceID, query, orderBy, sculptorCriteria.getLimit(), selectedLanguages, parsedFields);
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    private Queries findQueriesCommon(String agencyID, String query, String orderBy, String limit, String offset, List<String> lang, Set<String> parsedFields) {
        try {
            SculptorCriteria sculptorCriteria = queriesRest2DoMapper.getQueryCriteriaMapper().restCriteriaToSculptorCriteria(query, orderBy, limit, offset);

            // Add condition for specific or default locale
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            sculptorCriteria.setOrderByCaseCondition(QueryVersion.class, QueryVersionProperties.lifeCycleStatisticalResource().title().texts().locale(), selectedLanguages, OPERATOR, orderBy);

            // Find
            PagedResult<QueryVersion> entitiesPagedResult = commonService.findQueryVersions(agencyID, sculptorCriteria.getConditions(), sculptorCriteria.getPagingParameter());

            // Transform
            Queries queries = queriesDo2RestMapper.toQueries(entitiesPagedResult, agencyID, query, orderBy, sculptorCriteria.getLimit(), selectedLanguages, parsedFields);
            return queries;
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    private Multidatasets findMultidatasetsCommon(String agencyID, String resourceID, String query, String orderBy, String limit, String offset, List<String> lang, Set<String> parsedFields) {
        try {
            SculptorCriteria sculptorCriteria = multidatasetsRest2DoMapper.getMultidatasetCriteriaMapper().restCriteriaToSculptorCriteria(query, orderBy, limit, offset);

            // Add condition for specific or default locale
            List<String> selectedLanguages = RestCommonUtil.languagesRequestedToEffectiveLanguages(lang, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
            sculptorCriteria.setOrderByCaseCondition(MultidatasetVersion.class, MultidatasetVersionProperties.siemacMetadataStatisticalResource().title().texts().locale(), selectedLanguages,
                    OPERATOR, orderBy);

            // Find
            PagedResult<MultidatasetVersion> entitiesPagedResult = commonService.findMultidatasetVersions(agencyID, sculptorCriteria.getConditions(), sculptorCriteria.getPagingParameter());

            // Transform
            Multidatasets multidatasets = multidatasetsDo2RestMapper.toMultidatasets(entitiesPagedResult, agencyID, resourceID, query, orderBy, sculptorCriteria.getLimit(), selectedLanguages,
                    parsedFields);
            return multidatasets;
        } catch (Exception e) {
            throw manageException(e);
        }
    }

    // if sources is not empty, the user has introduced the languages. Otherwise, the dataset languages will be returned. The default language in common-metadata will be returned always.
    private List<String> languagesRequestedToEffectiveLanguages(List<ExternalItem> sourceLanguages, List<String> selectedLanguages) throws MetamacException {
        List<String> targets = null;
        if (CollectionUtils.isEmpty(selectedLanguages)) {
            targets = new ArrayList<String>();
            for (ExternalItem lang : sourceLanguages) {
                targets.add(lang.getCode().toLowerCase());
            }
            String languageDefault = configurationService.retrieveLanguageDefault();
            if (!targets.contains(languageDefault)) {
                targets.add(languageDefault);
            }
        } else {
            return RestCommonUtil.languagesRequestedToEffectiveLanguages(selectedLanguages, configurationService.retrieveLanguages(), configurationService.retrieveLanguageDefault());
        }

        return targets;
    }

    private String languagesRequestedToEffectiveLanguageForJsonStat(DatasetVersion source, List<String> selectedLanguages) throws MetamacException {
        String defaultLang = configurationService.retrieveLanguageDefault().toLowerCase();
        if (!CollectionUtils.isEmpty(selectedLanguages)) {
            String firstSelectedLang = selectedLanguages.get(0).toLowerCase();
            for (ExternalItem lang : source.getSiemacMetadataStatisticalResource().getLanguages()) {
                String langCode = lang.getCode().toLowerCase();
                if (Objects.equals(firstSelectedLang, langCode)) {
                    return firstSelectedLang;
                }
            }
        }
        return defaultLang;
    }

    /**
     * Throws response error, logging exception When the success response is tsv or csv, a response error must be xml because a response error in tsv or csv is not desirable.
     */
    private RestException manageExceptionResponse(Exception e) {
        RestException ex = manageException(e);

        return new RestException(ex.getException(), ex.getStatus(), "application/xml");
    }

    private void checkParameterData(Set<String> parsedFields, String field) {

        if (parsedFields.contains(field)) {
            org.siemac.metamac.rest.common.v1_0.domain.Exception exception = RestExceptionUtils.getException(RestCommonServiceExceptionType.PARAMETER_UNEXPECTED, field);
            throw new RestException(exception, Status.BAD_REQUEST);
        }
    }

    @Override
    public Response retrieveDatasetHead(String agencyID, String resourceID, String version) {
        if (!commonService.checkDatasetVersion(agencyID, resourceID, version)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok().build();
    }
}
