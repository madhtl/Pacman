package model;

import javax.swing.table.AbstractTableModel;

public class BoardTableModel extends AbstractTableModel {

    private final GameBoard gameBoard;
    
    public BoardTableModel(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
    }

    @Override
    public int getRowCount() {
        return gameBoard.getSize(); 
    }

    @Override
    public int getColumnCount() {
        return gameBoard.getWidth(); 
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return gameBoard.getCell(rowIndex, columnIndex);
    }

    // override getColumnName() for headers
    @Override
    public String getColumnName(int col) {
        return Integer.toString(col);
    }
}
