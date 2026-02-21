package com.zhiyiqianmian.translation.service;

import com.zhiyiqianmian.translation.entity.ComplianceRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 敏感词过滤器 - 核心服务层
 * 使用Trie树实现高效的敏感词匹配
 */
@Slf4j
@Component
public class SensitiveWordFilter {

    /**
     * Trie树节点
     */
    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        ComplianceRule rule = null;
        boolean isEnd = false;
    }

    private TrieNode root = new TrieNode();

    /**
     * 构建Trie树
     */
    public void buildTrie(List<ComplianceRule> rules) {
        root = new TrieNode();
        for (ComplianceRule rule : rules) {
            if (StringUtils.hasText(rule.getRuleContent())) {
                insertWord(rule.getRuleContent(), rule);
            }
        }
        log.info("敏感词Trie树构建完成，共{}个规则", rules.size());
    }

    /**
     * 插入词汇到Trie树
     */
    private void insertWord(String word, ComplianceRule rule) {
        TrieNode node = root;
        for (char c : word.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.isEnd = true;
        node.rule = rule;
    }

    /**
     * 查找文本中的所有敏感词
     */
    public List<MatchResult> findSensitiveWords(String text) {
        List<MatchResult> results = new ArrayList<>();
        if (!StringUtils.hasText(text)) {
            return results;
        }

        char[] chars = text.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            TrieNode node = root;
            int j = i;
            while (j < chars.length && node.children.containsKey(chars[j])) {
                node = node.children.get(chars[j]);
                if (node.isEnd && node.rule != null) {
                    // 找到匹配
                    MatchResult result = new MatchResult();
                    result.setRule(node.rule);
                    result.setStart(i);
                    result.setEnd(j + 1);
                    result.setMatchedText(text.substring(i, j + 1));
                    results.add(result);
                }
                j++;
            }
        }

        return results;
    }

    /**
     * 匹配结果
     */
    public static class MatchResult {
        private ComplianceRule rule;
        private int start;
        private int end;
        private String matchedText;

        public ComplianceRule getRule() {
            return rule;
        }

        public void setRule(ComplianceRule rule) {
            this.rule = rule;
        }

        public int getStart() {
            return start;
        }

        public void setStart(int start) {
            this.start = start;
        }

        public int getEnd() {
            return end;
        }

        public void setEnd(int end) {
            this.end = end;
        }

        public String getMatchedText() {
            return matchedText;
        }

        public void setMatchedText(String matchedText) {
            this.matchedText = matchedText;
        }
    }
}
