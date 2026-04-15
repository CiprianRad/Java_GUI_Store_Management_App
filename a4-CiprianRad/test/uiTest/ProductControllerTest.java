package uiTest;

import domain.entities.Product;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import service.ProductService;
import ui.GUI.ProductController;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class)
@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.Random.class)
class ProductControllerTest {

//    @Mock
//    private ProductService mockService;
//
//    private ProductController controller;
//
//    @Start
//    private void start(Stage stage) {
//        MockitoAnnotations.openMocks(this);
//
//        when(mockService.getAll()).thenReturn(Collections.emptyList());
//        controller = new ProductController(mockService);
//
//        stage.setScene(new Scene(controller.getView()));
//        stage.show();
//    }
//
//    private void setTextField(String fieldName, String value) throws Exception {
//        Field field = ProductController.class.getDeclaredField(fieldName);
//        field.setAccessible(true);
//        TextField tf = (TextField) field.get(controller);
//        org.testfx.util.WaitForAsyncUtils.waitForAsyncFx(500, () -> tf.setText(value));
//    }
//
//    private void setTextFieldId(String value) throws Exception {
//        Field field = ProductController.class.getDeclaredField("idField");
//        field.setAccessible(true);
//        TextField tf = (TextField) field.get(controller);
//        org.testfx.util.WaitForAsyncUtils.waitForAsyncFx(500, () -> tf.setText(value));
//    }
//
//    @Test
//    void testAddProduct_Success(FxRobot robot) throws Exception {
//        // Arrange
//        setTextField("nameField", "Test Product");
//        setTextField("categoryField", "Test Cat");
//        setTextField("priceField", "100");
//
//        // Act
//        robot.clickOn("Add");
//
//        // Assert
//        verify(mockService, times(1)).save(any(Product.class));
//    }
//
//    @Test
//    void testAddProduct_InvalidPrice_ShowsError(FxRobot robot) throws Exception {
//        setTextField("nameField", "Bad Product");
//        setTextField("priceField", "NOT_A_NUMBER");
//        robot.clickOn("Add");
//
//        robot.clickOn("OK");
//        verify(mockService, never()).save(any());
//    }
//
//    @Test
//    void testUpdateProduct_Success(FxRobot robot) throws Exception {
//        // Arrange
//        setTextFieldId("10"); // Simulate selecting an item (populates ID)
//        setTextField("nameField", "Updated Name");
//        setTextField("categoryField", "Updated Cat");
//        setTextField("priceField", "500");
//
//        // Act
//        robot.clickOn("Update");
//
//        // Assert
//        verify(mockService).update(any(Product.class));
//    }
//
//    @Test
//    void testUpdateProduct_NoSelection_ShowsWarning(FxRobot robot) throws Exception {
//        setTextFieldId("");
//
//        robot.clickOn("Update");
//
//        robot.clickOn("OK");
//        verify(mockService, never()).update(any());
//    }
//
//    @Test
//    void testDeleteProduct_NoSelection_ShowsWarning(FxRobot robot) {
//        robot.clickOn("Delete");
//
//        robot.clickOn("OK");
//        verify(mockService, never()).delete(anyInt());
//    }
}