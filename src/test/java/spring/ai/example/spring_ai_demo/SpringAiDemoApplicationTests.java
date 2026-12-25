package spring.ai.example.spring_ai_demo;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chroma.vectorstore.ChromaVectorStore;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = "spring.ai.openai.api-key=test-key")
class SpringAiDemoApplicationTests {

	@MockitoBean
	private ChromaVectorStore vectorStore;

	@Test
	void contextLoads() {
	}

}
