package junit

import de.ser.doxis4.agentserver.AgentExecutionResult
import org.junit.*
import synapps.AgentSample

class ExampleTests {

    Binding binding

    @BeforeClass
    static void initSessionPool() {
        AgentTester.initSessionPool()
    }

    @Before
    void retrieveBinding() {
        binding = AgentTester.retrieveBinding()
    }

    @Test
    void testForAgentResult() {
        def agent = new AgentSample()
        binding["AGENT_EVENT_OBJECT_CLIENT_ID"] = "SD07INT_DOC246d461cc8-b242-46ef-b269-a15cdec1171e182025-12-25T11:19:10.000Z012"
        def result = (AgentExecutionResult) agent.execute(binding.variables)
        assert result.resultCode == 0
        /*
        def agent = new GroovyAgent()
        binding["AGENT_EVENT_OBJECT_CLIENT_ID"] = "SD0bGENERIC_DOC24d79641cb-c437-4e39-81af-3051824baa25182021-01-14T10:09:04.857Z011"
        def result = (AgentExecutionResult)agent.execute(binding.variables)
        assert result.resultCode == 0
        assert result.executionMessage.contains("Linux")
        assert agent.eventInfObj instanceof IDocument
        */
    }

    /*
    @Test
    void testForJavaAgentMethod() {
        def agent = new JavaAgent()
        agent.initializeGroovyBlueline(binding.variables)
        assert agent.getServerVersion().contains("Linux")
    }
     */

    @After
    void releaseBinding() {
        AgentTester.releaseBinding(binding)
    }

    @AfterClass
    static void closeSessionPool() {
        AgentTester.closeSessionPool()
    }
}
