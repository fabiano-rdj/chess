package chessproject.gui;
import chessproject.model.*;
import chessproject.pieces.*;
import chessproject.service.Game;
import javax.swing.*;
import java.awt.*;
/** Swing view: sends clicks to Game and displays the resulting state. */
public class ChessWindow extends JFrame {
    private Game game = new Game();
    private Position selected;
    private final JButton[][] squares = new JButton[8][8];
    private final JLabel status = new JLabel();
    private final JTextArea history = new JTextArea(18,22);
    private final JTextArea captures = new JTextArea(5,22);
    /** Builds the window and connects the event listeners. */
    public ChessWindow() {
        super("Java Chess");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel board = new JPanel(new GridLayout(9,9));
        board.add(new JLabel(""));
        for (int col=0; col<8; col++) {
            board.add(new JLabel(""+(char)('A'+col), SwingConstants.CENTER));
        }
        for (int row=0; row<8; row++) {
            board.add(new JLabel(""+(8-row), SwingConstants.CENTER));
            for (int col=0; col<8; col++) {
                Position position = new Position(row,col);
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(65,65));
                button.setFont(new Font("Serif", Font.PLAIN, 40));
                button.setMargin(new Insets(0, 0, 0, 0));
                button.setHorizontalAlignment(SwingConstants.CENTER);
                button.setOpaque(true);
                button.setBorderPainted(false);
                button.addActionListener(e -> click(position));
                squares[row][col] = button;
                board.add(button);
            }
        }
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));
        history.setEditable(false);
        captures.setEditable(false);
        side.add(new JLabel("Move history"));
        side.add(new JScrollPane(history));
        side.add(new JLabel("Captured pieces"));
        side.add(new JScrollPane(captures));
        JButton restart = new JButton("Restart");
        restart.addActionListener(e -> restart());
        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> dispose());
        JPanel controls = new JPanel();
        controls.add(restart);
        controls.add(exit);
        add(status,BorderLayout.NORTH);
        add(board,BorderLayout.CENTER);
        add(side,BorderLayout.EAST);
        add(controls,BorderLayout.SOUTH);
        refresh();
        pack();
        setLocationRelativeTo(null);
    }
    /** Handles selecting a source square and then a destination. */
    private void click(Position position) {
        if (game.isOver()) return;
        Piece piece = game.getBoard().getPiece(position);
        if (selected == null) {
            if (piece == null || piece.getColor()!=game.getTurn()) {
                status.setText("Select a piece belonging to "+game.getTurn());
                return;
            }
            selected = position;
            refresh();
            return;
        }
        if (selected.equals(position)) {
            selected = null;
            refresh();
            return;
        }
        char promotion = 'Q';
        Piece moving = game.getBoard().getPiece(selected);
        if (moving instanceof Pawn && (position.getRow()==0 || position.getRow()==7)
                && game.isLegal(selected,position)) {
            String[] choices = {"Queen","Rook","Bishop","Knight"};
            int choice = JOptionPane.showOptionDialog(this,"Choose a piece","Promotion",
                JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,choices,choices[0]);
            if (choice<0) return;
            promotion = "QRBN".charAt(choice);
        }
        game.move(selected,position,promotion);
        selected = null;
        refresh();
    }
    /** Repaints the board and all information from the game model. */
    private void refresh() {
        for (int row=0; row<8; row++) {
            for (int col=0; col<8; col++) {
                Position pos = new Position(row,col);
                JButton button = squares[row][col];
                Piece piece = game.getBoard().getPiece(pos);
                button.setText(piece == null ? "" : chessSymbol(piece));
                button.setForeground(Color.BLACK);
                Color background = (row+col)%2==0 ? new Color(240,217,181) : new Color(181,136,99);
                if (pos.equals(selected)) background = new Color(245,210,70);
                button.setBackground(background);
            }
        }
        status.setText(game.getMessage()+ (game.isOver()?"":"   Turn: "+game.getTurn())
            +(selected==null?"":"   Selected: "+selected));
        history.setText(String.join("\n",game.getHistory()));
        captures.setText(String.join("\n",game.getCaptures()));
    }
    /** Returns the Unicode chess symbol for each piece. */
    private String chessSymbol(Piece piece) {
        String symbols = "\u2654\u2655\u2656\u2657\u2658\u2659\u265A\u265B\u265C\u265D\u265E\u265F";
        int index = "KQRBNPkqrbnp".indexOf(piece.getSymbol());
        if (index < 0) return String.valueOf(piece.getSymbol());
        return String.valueOf(symbols.charAt(index));
    }
    /** Starts a fresh game. */
    private void restart() {
        game = new Game();
        selected = null;
        refresh();
    }
    /** Launches Swing on its event dispatch thread. @param args unused */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChessWindow().setVisible(true));
    }
}