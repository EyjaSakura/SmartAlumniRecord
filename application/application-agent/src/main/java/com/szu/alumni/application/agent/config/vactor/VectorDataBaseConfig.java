package com.szu.alumni.application.agent.config.vactor;


import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.RedisTemplate;

import java.nio.charset.Charset;
import java.util.List;

/**
 * 向量数据库的配置和初始化数据配置
 */
@Configuration
@RequiredArgsConstructor
public class VectorDataBaseConfig {

    private final VectorStore vectorStore;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Value("classpath:document/ops.txt")
    private Resource ops;

    @PostConstruct
    public void init(){
        // 1. 读取文件信息并设置字符集
        TextReader textReader = new TextReader(ops);
        textReader.setCharset(Charset.defaultCharset());
        // 2. 文件转化为向量（开启分词）
        List<Document> transform = new TokenTextSplitter().transform(textReader.read());
        // 3. 载入数据库需要去重
        // 3.1 获取文件源
        String source = (String)textReader.getCustomMetadata().get("source");
        // 3.2加密
        String redisKey = "V1.0.1:" + source.hashCode();
        // 判断是否已经存在
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1");
        if(Boolean.TRUE.equals(absent)){
            // 3.3 载入数据库
            vectorStore.add(transform);
        }else{
            System.out.println("版本未变化，无需重新加载");
        }
    }

    /**
     * 创建检索增强生成(RAG)的增强器组件
     * RAG技术通过检索相关文档增强大模型的回答能力，使模型能基于检索到的上下文生成更准确的结果
     *
     * @return RetrievalAugmentationAdvisor 检索增强顾问，用于在对话流程中自动检索相关文档
     */
    @Bean
    public RetrievalAugmentationAdvisor retrievalAugmentationAdvisor(){
        // 1. 构建向量存储文档检索器
        // 向量存储(VectorStore)是RAG的核心组件，用于存储和检索文档的向量表示
        VectorStoreDocumentRetriever vectorStoreDocumentRetriever = VectorStoreDocumentRetriever
                .builder()
                .vectorStore(vectorStore)  // 注入向量存储实例(如RedisVectorStore)，用于实际的向量检索操作
                .build();

        // 2. 构建并返回检索增强顾问
        // 该组件会在模型生成回答前，自动调用检索器获取相关文档，并将文档内容作为上下文传递给模型
        return RetrievalAugmentationAdvisor
                .builder()
                .documentRetriever(vectorStoreDocumentRetriever)  // 关联文档检索器，指定使用哪个检索器获取相关文档
                .build();
    }
}
