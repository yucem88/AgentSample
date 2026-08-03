package synapps;

import com.ser.blueline.IDocument;
import com.ser.blueline.IInformationObject;
import com.ser.blueline.bpm.ITask;
import de.ser.doxis4.agentserver.UnifiedAgent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AgentSample extends UnifiedAgent {

    private final Logger log = LogManager.getLogger(this.getClass().getName());

    @Override
    protected Object execute() {
        log.info("Initiated " + this.getClass().getName());
        //start as false, once the objective of the agent is met, change status=true
        boolean status=false;

        try {
            IDocument doc;
            if(getEventInfObj() instanceof IDocument) {
                log.info("Information Object is an IDocument");
                doc = getEventDocument();
            }
            else if(getEventInfObj() instanceof ITask){
                log.info("Information Object is an ITask");
                IInformationObject informationObject = getEventTask().getProcessInstance().getMainInformationObject();
                if(informationObject == null)
                    return resultError("Task doesnt have a main information object"); //no document in the workflow
                if(!(informationObject instanceof IDocument))
                    return resultError("Task main information object is not an IDocument"); //linked object is not a document
                doc = (IDocument) informationObject;
            }
            else{
                log.error("Information Object is not an IDocument nor an ITask");
                return resultError("Unsupported information object, only ITask and IDocument are supported");
            }
            if(doc == null) return resultError("Couldn't find Main Document");

            log.debug("Applying metadata change");
            doc.setDescriptorValue("METADATA","test");
            log.debug("metadata changed");
            log.debug("committing");
            doc.commit();
            log.debug("committed");

            // there should be some more meaningful validation check for agent result
            status=true;
            log.info("Agent completed successfully");
            if (status)
                return resultSuccess("agent completed successfully");

            return resultRestart("agent completed with error");
        } catch (Exception e) {
            log.error(e.getMessage());
            e.printStackTrace();
            return resultRestart("agent completed with error");
        }
    }

}