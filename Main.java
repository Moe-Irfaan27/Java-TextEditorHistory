package TextEditorHistory.src.editor;

public class Main {

    public static void main(String[] args) throws InterruptedException {

        UndoRedoManager manager = new UndoRedoManager();

        manager.addOperation(OperationType.INSERT, 10);
        Thread.sleep(10);
        manager.addOperation(OperationType.DELETE, 5);
        Thread.sleep(10);
        manager.addOperation(OperationType.REPLACE, 8);
        Thread.sleep(10);
        manager.addOperation(OperationType.INSERT, 12);

        manager.printHistory();

        System.out.println("Undo 2 steps");
        manager.undo(2);
        manager.printHistory();

        System.out.println("Redo 1 step");
        manager.redo(1);
        manager.printHistory();

        System.out.println("Merge last 2 operations");
        manager.mergeLastK(2);
        manager.printHistory();

        System.out.println("Reverse segment (1 to 5)");
        manager.reverseHistorySegment(1, 5);
        manager.printHistory();

        System.out.println("Remove older than now");
        manager.removeOlderThan(System.currentTimeMillis());
        manager.printHistory();
    }
}
