package com.ui_utils.gui;

import com.ui_utils.MainClient;
import com.ui_utils.UiPackets;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundContainerButtonClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.inventory.ContainerInput;

import javax.swing.*;
import java.awt.Color;
import java.awt.Font;

// swing windows for sending custom click slot / button click packets, everything here runs on the swing event dispatch thread
final class FabricatePacketWindow {
    private static final Font MONOSPACE = new Font(Font.MONOSPACED, Font.PLAIN, 10);
    private static final Color DARK_WHITE = new Color(220, 220, 220);
    private static final int LABEL_X = 25;
    private static final int FIELD_X = 125;
    private static final int STATUS_DURATION_MS = 1500;

    private FabricatePacketWindow() {
    }

    static void open() {
        JFrame frame = createFrame("Choose Packet", 100);

        JButton clickSlotButton = createButton("Click Slot");
        clickSlotButton.setBounds(100, 25, 110, 20);
        clickSlotButton.addActionListener(_ -> {
            frame.dispose();
            openClickSlotWindow();
        });

        JButton buttonClickButton = createButton("Button Click");
        buttonClickButton.setBounds(250, 25, 110, 20);
        buttonClickButton.addActionListener(_ -> {
            frame.dispose();
            openButtonClickWindow();
        });

        frame.add(clickSlotButton);
        frame.add(buttonClickButton);
        frame.setVisible(true);
    }

    private static void openClickSlotWindow() {
        JFrame frame = createFrame("Click Slot Packet", 300);

        JTextField syncIdField = addField(frame, "Sync Id:", "", 25);
        JTextField revisionField = addField(frame, "Revision:", "", 50);
        JTextField slotField = addField(frame, "Slot:", "", 75);
        JTextField buttonField = addField(frame, "Button:", "", 100);
        JComboBox<ContainerInput> actionField = addActionField(frame);
        JTextField timesToSendField = addField(frame, "Times to send:", "1", 190);

        addSendRow(frame, 150, (delay, statusLabel) -> {
            Integer syncId = parseInt(syncIdField, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer revision = parseInt(revisionField, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer slot = parseInt(slotField, Short.MIN_VALUE, Short.MAX_VALUE);
            Integer button = parseInt(buttonField, Byte.MIN_VALUE, Byte.MAX_VALUE);
            Integer timesToSend = parseInt(timesToSendField, 1, Integer.MAX_VALUE);
            ContainerInput action = (ContainerInput) actionField.getSelectedItem();

            if (syncId == null || revision == null || slot == null || button == null || timesToSend == null || action == null) {
                showStatus(statusLabel, false, "Invalid arguments!");
                return;
            }

            send(new ServerboundContainerClickPacket(syncId, revision, slot.shortValue(), button.byteValue(), action, new Int2ObjectArrayMap<>(), HashedStack.EMPTY),
                    delay, timesToSend, statusLabel);
        });

        frame.setVisible(true);
    }

    private static void openButtonClickWindow() {
        JFrame frame = createFrame("Button Click Packet", 250);

        JTextField syncIdField = addField(frame, "Sync Id:", "", 25);
        JTextField buttonIdField = addField(frame, "Button Id:", "", 50);
        JTextField timesToSendField = addField(frame, "Times to send:", "1", 130);

        addSendRow(frame, 95, (delay, statusLabel) -> {
            Integer syncId = parseInt(syncIdField, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer buttonId = parseInt(buttonIdField, Integer.MIN_VALUE, Integer.MAX_VALUE);
            Integer timesToSend = parseInt(timesToSendField, 1, Integer.MAX_VALUE);

            if (syncId == null || buttonId == null || timesToSend == null) {
                showStatus(statusLabel, false, "Invalid arguments!");
                return;
            }

            send(new ServerboundContainerButtonClickPacket(syncId, buttonId), delay, timesToSend, statusLabel);
        });

        frame.setVisible(true);
    }

    // packets with "Delay" checked go through the normal send path, so "Send packets" / "Delay packets" apply to them,
    // packets without it are written straight to the connection
    private static void send(Packet<?> packet, boolean delay, int timesToSend, JLabel statusLabel) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null) {
            showStatus(statusLabel, false, "You must be connected to a server!");
            return;
        }

        mc.execute(() -> {
            ClientPacketListener connection = mc.getConnection();
            if (connection == null) {
                MainClient.LOGGER.warn("Minecraft connection was null while sending fabricated packets.");
                return;
            }
            for (int i = 0; i < timesToSend; i++) {
                if (delay) {
                    connection.send(packet);
                } else {
                    UiPackets.sendDirectly(connection, packet);
                }
            }
        });
        showStatus(statusLabel, true, "Sent successfully!");
    }

    private interface SendAction {
        void send(boolean delay, JLabel statusLabel);
    }

    // adds the "Send" button, "Delay" checkbox and status label in one row
    private static void addSendRow(JFrame frame, int y, SendAction action) {
        JLabel statusLabel = new JLabel();
        statusLabel.setVisible(false);
        statusLabel.setFocusable(false);
        statusLabel.setFont(MONOSPACE);
        statusLabel.setBounds(210, y, 190, 20);

        JCheckBox delayBox = new JCheckBox("Delay");
        delayBox.setBounds(115, y, 85, 20);
        delayBox.setFont(MONOSPACE);
        delayBox.setFocusable(false);

        JButton sendButton = createButton("Send");
        sendButton.setBounds(LABEL_X, y, 75, 20);
        sendButton.addActionListener(_ -> action.send(delayBox.isSelected(), statusLabel));

        frame.add(sendButton);
        frame.add(delayBox);
        frame.add(statusLabel);
    }

    private static JFrame createFrame(String title, int height) {
        JFrame frame = new JFrame(title);
        frame.setBounds(0, 0, 450, height);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);
        return frame;
    }

    private static void addLabel(JFrame frame, String text, int y) {
        JLabel label = new JLabel(text);
        label.setFocusable(false);
        label.setFont(MONOSPACE);
        label.setBounds(LABEL_X, y, 100, 20);
        frame.add(label);
    }

    private static JTextField addField(JFrame frame, String label, String initialValue, int y) {
        addLabel(frame, label, y);
        JTextField field = new JTextField(initialValue);
        field.setFont(MONOSPACE);
        field.setBounds(FIELD_X, y, 100, 20);
        frame.add(field);
        return field;
    }

    private static JComboBox<ContainerInput> addActionField(JFrame frame) {
        int y = 125;
        addLabel(frame, "Action:", y);
        JComboBox<ContainerInput> field = new JComboBox<>(ContainerInput.values());
        field.setFocusable(false);
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setBackground(DARK_WHITE);
        field.setFont(MONOSPACE);
        field.setBounds(FIELD_X, y, 100, 20);
        frame.add(field);
        return field;
    }

    private static JButton createButton(String label) {
        JButton button = new JButton(label);
        button.setFocusable(false);
        button.setBorder(BorderFactory.createEtchedBorder());
        button.setBackground(DARK_WHITE);
        button.setFont(MONOSPACE);
        return button;
    }

    // shows a status message for a short time
    private static void showStatus(JLabel statusLabel, boolean success, String text) {
        statusLabel.setForeground(success ? Color.GREEN.darker() : Color.RED.darker());
        statusLabel.setText(text);
        statusLabel.setVisible(true);

        // restart the hide timer so a newer status is not hidden early by an older one
        if (statusLabel.getClientProperty("hideTimer") instanceof Timer oldTimer) {
            oldTimer.stop();
        }
        Timer timer = new Timer(STATUS_DURATION_MS, _ -> {
            statusLabel.setVisible(false);
            statusLabel.setText("");
        });
        timer.setRepeats(false);
        timer.start();
        statusLabel.putClientProperty("hideTimer", timer);
    }

    // returns null if the field does not contain an integer within [min, max]
    private static Integer parseInt(JTextField field, int min, int max) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            return value >= min && value <= max ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
