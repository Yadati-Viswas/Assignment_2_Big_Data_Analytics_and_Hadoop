package com.example;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;
import java.io.IOException;
import java.util.*;

public class DocumentSimilarityMapper extends Mapper<LongWritable, Text, Text, Text> {
    private Map<String, Set<String>> documents = new LinkedHashMap<>();

    @Override
    protected void map(LongWritable key, Text value, Context context) throws IOException, InterruptedException {
        String line = value.toString().trim();
        if (line.isEmpty()) {
            return;
        }
        String[] tokens = line.split("\\s+");
        if (tokens.length < 2) {
            return;
        }
        String docId = tokens[0];
        Set<String> wordSet = new HashSet<>();
        for (int i = 1; i < tokens.length; i++) {
            wordSet.add(tokens[i].toLowerCase());
        }
        documents.put(docId, wordSet);
    }

    @Override
    protected void cleanup(Context context) throws IOException, InterruptedException {
        List<String> docIds = new ArrayList<>(documents.keySet());

        for (int i = 0; i < docIds.size(); i++) {
            for (int j = i + 1; j < docIds.size(); j++) {
                String docA = docIds.get(i);
                String docB = docIds.get(j);
                Set<String> setA = documents.get(docA);
                Set<String> setB = documents.get(docB);
                Set<String> intersection = new HashSet<>(setA);
                intersection.retainAll(setB);
                Set<String> union = new HashSet<>(setA);
                union.addAll(setB);
                double similarity = 0.0;
                if (!union.isEmpty()) {
                    similarity = (double) intersection.size() / union.size();
                }
                String similarityStr = String.format("%.2f", similarity);
                context.write(new Text(docA + ", " + docB), new Text("Similarity: " + similarityStr));
            }
        }
    }
}
