import ru.ArAdSn.app.SimShopModel;
import ru.ArAdSn.infrastructure.JsonSimSaleRepository;
import ru.ArAdSn.ui.SimShopController;
import ru.ArAdSn.ui.SwingSimShopView;

import javax.swing.*;

void main() {
    SwingUtilities.invokeLater(() -> {
        SimShopModel model = new SimShopModel(new JsonSimSaleRepository(Path.of("data/sim-sales-example.json")));
        SwingSimShopView view = new SwingSimShopView();
        SimShopController controller = new SimShopController(model, view);
        view.setListener(controller);
        view.setVisible(true);
        controller.onFilterChanged(); // первичная отрисовка
    });
}