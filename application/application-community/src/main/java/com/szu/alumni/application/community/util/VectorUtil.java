package com.szu.alumni.application.community.util;

import lombok.extern.slf4j.Slf4j;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

/**
 * 向量工具类
 * 提供向量归一化、相似度计算、序列化等功能
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
public class VectorUtil {

    /**
     * L2归一化
     * 将向量转换为单位向量（模长为1）
     * 
     * @param vector 原始向量
     * @return 归一化后的向量
     */
    public static float[] normalize(float[] vector) {
        if (vector == null || vector.length == 0) {
            return new float[0];
        }

        // 计算向量的L2范数（模长）
        double norm = 0.0;
        for (float v : vector) {
            norm += v * v;
        }
        norm = Math.sqrt(norm);

        // 避免除以0
        if (norm < 1e-10) {
            log.warn("向量范数接近0，返回原向量");
            return vector;
        }

        // 归一化
        float[] normalized = new float[vector.length];
        for (int i = 0; i < vector.length; i++) {
            normalized[i] = (float) (vector[i] / norm);
        }

        return normalized;
    }

    /**
     * 计算余弦相似度
     * 用于衡量两个向量的相似程度，值域为[-1, 1]
     * 值越接近1表示越相似
     * 
     * @param vec1 向量1
     * @param vec2 向量2
     * @return 余弦相似度
     */
    public static double cosineSimilarity(float[] vec1, float[] vec2) {
        if (vec1 == null || vec2 == null || vec1.length != vec2.length) {
            log.warn("向量为空或维度不匹配: vec1.length={}, vec2.length={}", 
                vec1 != null ? vec1.length : 0, 
                vec2 != null ? vec2.length : 0);
            return 0.0;
        }

        // 计算点积
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < vec1.length; i++) {
            dotProduct += vec1[i] * vec2[i];
            norm1 += vec1[i] * vec1[i];
            norm2 += vec2[i] * vec2[i];
        }

        // 计算余弦相似度
        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator < 1e-10) {
            return 0.0;
        }

        return dotProduct / denominator;
    }

    /**
     * 拼接多个向量
     * 用于组合不同特征的向量
     * 
     * @param vectors 向量数组
     * @return 拼接后的向量
     */
    public static float[] concatenate(float[]... vectors) {
        if (vectors == null || vectors.length == 0) {
            return new float[0];
        }

        // 计算总长度
        int totalLength = 0;
        for (float[] vector : vectors) {
            if (vector != null) {
                totalLength += vector.length;
            }
        }

        // 拼接向量
        float[] result = new float[totalLength];
        int offset = 0;
        for (float[] vector : vectors) {
            if (vector != null) {
                System.arraycopy(vector, 0, result, offset, vector.length);
                offset += vector.length;
            }
        }

        return result;
    }

    /**
     * 向量序列化为字节数组（小端序）
     * 用于存储到Redis
     * 
     * @param vector 向量
     * @return 字节数组
     */
    public static byte[] serializeVector(float[] vector) {
        if (vector == null || vector.length == 0) {
            return new byte[0];
        }

        // 创建ByteBuffer，使用小端序（RedisStack要求）
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * Float.BYTES)
                .order(ByteOrder.LITTLE_ENDIAN);

        // 写入所有float值
        for (float v : vector) {
            buffer.putFloat(v);
        }

        return buffer.array();
    }

    /**
     * 字节数组反序列化为向量
     * 从Redis读取向量时使用
     * 
     * @param bytes 字节数组
     * @return 向量
     */
    public static float[] deserializeVector(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return new float[0];
        }

        // 创建ByteBuffer，使用小端序
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);

        // 读取所有float值
        int size = bytes.length / Float.BYTES;
        float[] vector = new float[size];
        for (int i = 0; i < size; i++) {
            vector[i] = buffer.getFloat();
        }

        return vector;
    }

    /**
     * 创建零向量
     * 
     * @param dimension 维度
     * @return 零向量
     */
    public static float[] zeros(int dimension) {
        return new float[dimension];
    }

    /**
     * 创建随机向量（用于测试）
     * 
     * @param dimension 维度
     * @return 随机向量（已归一化）
     */
    public static float[] random(int dimension) {
        float[] vector = new float[dimension];
        for (int i = 0; i < dimension; i++) {
            vector[i] = (float) (Math.random() * 2 - 1); // [-1, 1]
        }
        return normalize(vector);
    }

    /**
     * 向量加权平均
     * 用于构建用户画像向量
     * 
     * @param vectors 向量数组
     * @param weights 权重数组（需要与vectors长度一致）
     * @return 加权平均向量
     */
    public static float[] weightedAverage(float[][] vectors, double[] weights) {
        if (vectors == null || vectors.length == 0 || weights == null || weights.length != vectors.length) {
            log.warn("向量数组或权重数组无效");
            return new float[0];
        }

        // 获取向量维度
        int dimension = vectors[0].length;
        float[] result = new float[dimension];
        double totalWeight = 0.0;

        // 计算加权和
        for (int i = 0; i < vectors.length; i++) {
            if (vectors[i] != null && vectors[i].length == dimension) {
                double weight = weights[i];
                for (int j = 0; j < dimension; j++) {
                    result[j] += vectors[i][j] * weight;
                }
                totalWeight += weight;
            }
        }

        // 归一化（除以总权重）
        if (totalWeight > 1e-10) {
            for (int i = 0; i < dimension; i++) {
                result[i] /= totalWeight;
            }
        }

        return result;
    }

    /**
     * 检查向量是否有效
     * 
     * @param vector 向量
     * @param expectedDimension 期望的维度
     * @return 是否有效
     */
    public static boolean isValid(float[] vector, int expectedDimension) {
        if (vector == null || vector.length != expectedDimension) {
            return false;
        }

        // 检查是否包含NaN或无穷大
        for (float v : vector) {
            if (Float.isNaN(v) || Float.isInfinite(v)) {
                return false;
            }
        }

        return true;
    }

    /**
     * 向量转为字符串（用于调试）
     * 
     * @param vector 向量
     * @param maxElements 最多显示的元素数量
     * @return 字符串表示
     */
    public static String toString(float[] vector, int maxElements) {
        if (vector == null) {
            return "null";
        }
        if (vector.length == 0) {
            return "[]";
        }

        int displayCount = Math.min(vector.length, maxElements);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < displayCount; i++) {
            sb.append(String.format("%.4f", vector[i]));
            if (i < displayCount - 1) {
                sb.append(", ");
            }
        }
        if (vector.length > maxElements) {
            sb.append(", ... (total: ").append(vector.length).append(")");
        }
        sb.append("]");
        return sb.toString();
    }
}
