package synapps;

import com.ser.blueline.*;
import com.ser.blueline.bpm.IBpmService;
import com.ser.blueline.metaDataComponents.IArchiveClass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class ExampleFunctions {
    private final ISession session;
    private final IDocumentServer documentServer;
    private final IBpmService bpmService;

    private final Logger log = LogManager.getLogger(this.getClass().getName());

    public ExampleFunctions(ISession session){
        this.session = session;
        this.documentServer = session.getDocumentServer();
        this.bpmService = session.getBpmService();
    }

    public boolean changeDescriptorValue(IInformationObject object, String descriptorName, String descriptorValue){
        try {
            object.setDescriptorValue(descriptorName,descriptorValue);
            object.commit();
        } catch (Exception e) {
            log.error("Error changing descriptor value");
            log.error(e.getMessage());
            e.printStackTrace();
            return false;
        }
        log.debug("descriptor value changed");
        return true;
    }

    private String getWhereClause(String searchCriteria,String searchCriteriaVal) {
        return searchCriteria + " IN '" + searchCriteriaVal + "'";
    }

    private String[] getDatabaseByClass(String archiveClassName) {
        IArchiveClass archiveClass = documentServer.getArchiveClassByName(session, archiveClassName);
        log.debug("Archive class id is: {}", archiveClass.getID());
        IDatabase database = session.getDatabase(archiveClass.getDefaultDatabaseID());
        return new String[]{ database.getDatabaseName() };
    }

    public IInformationObject[] createQuery(String[] dbNames , String whereClause , int maxHits) {
        ISerClassFactory classFactory = documentServer.getClassFactory();
        if(classFactory == null) {
            log.error("Class factory is not initialized");
            return null;
        }
        IQueryParameter que = classFactory.getQueryParameterInstance(
                session ,
                dbNames ,
                classFactory.getExpressionInstance(whereClause) ,
                null,null);
        if(que == null) {
            log.error("Query is not initialized");
            return null;
        }
        que.setMaxHits(maxHits);
        que.setHitLimit(maxHits + 1);
        que.setHitLimitThreshold(maxHits + 1);
        IDocumentHitList hits = documentServer.query(que, session);
        if(hits == null) {
            log.error("Document hitlist is null");
            return null;
        }
        else {
            return hits.getInformationObjects();
        }
    }

    private <T extends IInformationObject> List<T> convertInformationObjects(
            IInformationObject[] iInformationObjects, Class<T> type) {

        List<T> result = new ArrayList<>();

        if (iInformationObjects == null || iInformationObjects.length < 1) {
            log.info("No {} found", type.getSimpleName());
            return result;
        }

        log.info("iInformationObjects.length: " + iInformationObjects.length);
        for (IInformationObject iInformationObject : iInformationObjects) {
            log.info("Collecting " + type.getSimpleName() + ": " + iInformationObject.getID());
            result.add(type.cast(iInformationObject));
        }
        return result;
    }

    public IInformationObject[] executeQuery(String archiveClassName, String descriptor, String value, int maxResults) {
        String[] targetDBs = getDatabaseByClass(archiveClassName);
        String whereClause = getWhereClause(descriptor, value);
        IInformationObject[] hitList = createQuery(targetDBs, whereClause, maxResults);
        return hitList;
    }

    public <T extends IInformationObject> List<T> executeQuery(String archiveClassName, Class<T> type, String descriptor, String value, int maxResults) {
        String[] targetDBs = getDatabaseByClass(archiveClassName);
        String whereClause = getWhereClause(descriptor, value);
        IInformationObject[] hitList = createQuery(targetDBs, whereClause, maxResults);
        return convertInformationObjects(hitList,type);
    }
}
