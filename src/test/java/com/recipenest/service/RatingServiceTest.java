package com.recipenest.service;

import com.recipenest.dao.CommentDAO;
import com.recipenest.dao.RatingDAO;
import com.recipenest.exception.ServiceException;
import com.recipenest.exception.UnauthorizedActionException;
import com.recipenest.model.Comment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingDAO ratingDAO;

    @Mock
    private CommentDAO commentDAO;

    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        ratingService = new RatingService(ratingDAO, commentDAO);
    }

    @Test
    void rateRecipe_validInput_savesRating() throws Exception {
        when(ratingDAO.addOrUpdateRating(1, 5, 4)).thenReturn(true);

        assertTrue(ratingService.rateRecipe(1, 5, 4));
        verify(ratingDAO).addOrUpdateRating(1, 5, 4);
    }

    @Test
    void rateRecipe_outOfRangeStars_throwsServiceException() {
        assertThrows(ServiceException.class, () -> ratingService.rateRecipe(1, 5, 6));
        verifyNoInteractions(ratingDAO);
    }

    @Test
    void rateRecipe_unauthenticatedUser_throwsUnauthorizedActionException() {
        assertThrows(UnauthorizedActionException.class, () -> ratingService.rateRecipe(0, 5, 5));
        verifyNoInteractions(ratingDAO);
    }

    @Test
    void addComment_validInput_savesComment() throws Exception {
        when(commentDAO.addComment(any(Comment.class))).thenReturn(true);

        assertTrue(ratingService.addComment(1, 5, "Delicious recipe!"));
        verify(commentDAO).addComment(any(Comment.class));
    }

    @Test
    void addComment_blankText_throwsServiceException() {
        assertThrows(ServiceException.class, () -> ratingService.addComment(1, 5, "   "));
        verifyNoInteractions(commentDAO);
    }

    @Test
    void getCommentsForRecipe_returnsComments() throws Exception {
        when(commentDAO.getCommentsByRecipe(5)).thenReturn(List.of(new Comment(), new Comment()));

        assertEquals(2, ratingService.getCommentsForRecipe(5).size());
    }
}