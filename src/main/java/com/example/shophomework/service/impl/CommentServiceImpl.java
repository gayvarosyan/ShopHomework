package com.example.shophomework.service.impl;

import com.example.shophomework.dto.CommentDTO;
import com.example.shophomework.entity.Comment;
import com.example.shophomework.entity.Product;
import com.example.shophomework.entity.User;
import com.example.shophomework.repository.CommentRepository;
import com.example.shophomework.service.CommentService;
import com.example.shophomework.service.ProductService;
import com.example.shophomework.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final ProductService productService;
    private final UserService userService;

    @Override
    public List<CommentDTO> getCommentsByProduct(Long productId) {
        return commentRepository.findByProductId(productId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CommentDTO createComment(CommentDTO commentDTO, Long userId) {
        Product product = productService.findById(commentDTO.getProductId());
        User user = userService.findUserEntityById(userId);

        Comment comment = new Comment();
        comment.setComment(commentDTO.getComment());
        comment.setProduct(product);
        comment.setUser(user);

        Comment saved = commentRepository.save(comment);
        return convertToDTO(saved);
    }

    @Override
    public void deleteComment(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new RuntimeException("Comment not found with id: " + id);
        }
        commentRepository.deleteById(id);
    }

    private CommentDTO convertToDTO(Comment comment) {
        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setComment(comment.getComment());
        dto.setProductId(comment.getProduct().getId());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUserName(comment.getUser().getName());
        dto.setUserSurname(comment.getUser().getSurname());
        return dto;
    }
}

