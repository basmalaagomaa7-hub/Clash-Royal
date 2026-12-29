import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

/**
 * Mouse + keyboard controls.
 *  - Drag a card from the hand and release it on the field, OR
 *  - click a card (or press 1-4), then click on the field.
 *  - ESC cancels the selection.
 *  - M mutes / unmutes sound.
 */
public class InputHandler implements MouseListener, MouseMotionListener, KeyListener {
    private GamePanel panel;
    private int selectedCard = -1;

    /** ADDED: true while the mouse button is held after pressing a card. */
    private boolean dragging;

    public InputHandler(GamePanel panel) {
        this.panel = panel;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        panel.requestFocusInWindow();
        if (panel.isGameOver()) {
            selectedCard = -1;
            panel.startGame();
            return;
        }
        int idx = panel.getCardIndexAt(e.getX(), e.getY());
        if (idx >= 0) {
            selectedCard = idx;
            dragging = true;
            panel.setSelection(selectedCard, e.getPoint());
            return;
        }
        if (selectedCard >= 0 && e.getY() < Arena.HEIGHT) {
            tryPlay(e.getX(), e.getY());
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (!dragging) {
            return;
        }
        dragging = false;
        if (selectedCard >= 0 && e.getY() < Arena.HEIGHT) {
            tryPlay(e.getX(), e.getY());
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_M) {
            SoundManager.toggleMute();
            return;
        }
        if (panel.isGameOver()) {
            if (code == KeyEvent.VK_ENTER) {
                selectedCard = -1;
                panel.startGame();
            }
            return;
        }
        int idx = -1;
        if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_4) {
            idx = code - KeyEvent.VK_1;
        } else if (code >= KeyEvent.VK_NUMPAD1 && code <= KeyEvent.VK_NUMPAD4) {
            idx = code - KeyEvent.VK_NUMPAD1;
        }
        if (idx >= 0) {
            selectedCard = (selectedCard == idx) ? -1 : idx; // press again to cancel
        } else if (code == KeyEvent.VK_ESCAPE) {
            selectedCard = -1;
        }
        panel.setSelection(selectedCard, panel.getMousePosition());
    }

    // ---------- ADDED ----------

    /** ADDED: moves the drop preview while dragging. */
    @Override
    public void mouseDragged(MouseEvent e) {
        panel.setSelection(selectedCard, e.getPoint());
    }

    /** ADDED: moves the drop preview after selecting with a click or 1-4. */
    @Override
    public void mouseMoved(MouseEvent e) {
        panel.setSelection(selectedCard, e.getPoint());
    }

    /** ADDED: plays the selected card; flashes it red if not allowed. */
    private void tryPlay(int x, int y) {
        int idx = selectedCard;
        boolean ok = panel.getPlayer().playCard(idx, x, y, panel.getArena());
        if (ok) {
            selectedCard = -1;
        } else {
            panel.flashCard(idx);
            SoundManager.play("invalid");
        }
        panel.setSelection(selectedCard, new Point(x, y));
    }

    // unused interface methods (Java requires them)
    @Override public void mouseClicked(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e) { }
    @Override public void mouseExited(MouseEvent e) { }
    @Override public void keyReleased(KeyEvent e) { }
    @Override public void keyTyped(KeyEvent e) { }
}
