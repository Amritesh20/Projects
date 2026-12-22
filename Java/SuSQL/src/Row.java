import java.util.ArrayList;

public class Row {

    private ArrayList<Object> cells;

    public Row() {
        cells = new ArrayList<>();
    }

    public void addCell(Object value) {
        cells.add(value);
    }

    public Object getCell(int index) {
        return cells.get(index);
    }

    public void updateCell(int index, Object value) {
        cells.set(index, value);
    }

    public void deleteCell(int index) {
        cells.remove(index);
    }

    public int size() {
        return cells.size();
    }

    public ArrayList<Object> getCells() {
        return new ArrayList<>(cells);
    }

    @Override
    public String toString() {
        return cells.toString();
    }
}
