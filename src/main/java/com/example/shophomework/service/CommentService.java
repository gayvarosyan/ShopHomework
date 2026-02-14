package com.example.shophomework.service;

import com.example.shophomework.dto.CommentDTO;

import java.util.List;

public interface CommentService {
    List<CommentDTO> getCommentsByProduct(Long productId);
    CommentDTO createComment(CommentDTO commentDTO, Long userId);
    void deleteComment(Long id);
}

