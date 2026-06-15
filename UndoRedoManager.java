package TextEditorHistory.src.editor;

public class UndoRedoManager {

    private EditOperation head;
    private EditOperation tail;
    private EditOperation current;

    private int nextId = 1;

    //ADD NEW OPERATION
    
    public void addOperation(OperationType type, int charCount) {

        long timestamp = System.currentTimeMillis();
        EditOperation newOp =
                new EditOperation(nextId++, type, timestamp, charCount);

        if (head == null) {
            head = tail = current = newOp;
            return;
        }

        // If current is not at tail, delete redo history
        if (current != tail) {
            deleteAfter(current);
        }

        // Append to tail
        tail.next = newOp;
        newOp.prev = tail;
        tail = newOp;
        current = newOp;
    }

    //DELETE REDO HISTORY

    private void deleteAfter(EditOperation node) {
        EditOperation temp = node.next;
        while (temp != null) {
            EditOperation next = temp.next;
            temp.prev = null;
            temp.next = null;
            temp = next;
        }
        node.next = null;
        tail = node;
    }

    //UNDO

    public void undo(int steps) {
        while (steps > 0 && current != null && current.prev != null) {
            current = current.prev;
            steps--;
        }
    }

    //REDO

    public void redo(int steps) {
        while (steps > 0 && current != null && current.next != null) {
            current = current.next;
            steps--;
        }
    }

    //MERGE LAST K OPERATIONS

    public void mergeLastK(int k) {

        if (current == null)
            throw new IllegalStateException("No operations to merge.");

        EditOperation temp = current;
        int count = 1;

        while (count < k && temp.prev != null) {
            temp = temp.prev;
            count++;
        }

        if (count < k)
            throw new IllegalArgumentException("Not enough operations to merge.");

        EditOperation start = temp;
        EditOperation end = current;

        int totalChars = 0;
        EditOperation walker = start;
        while (walker != end.next) {
            totalChars += walker.charCount;
            walker = walker.next;
        }

        EditOperation merged =
                new EditOperation(nextId++, OperationType.REPLACE,
                        System.currentTimeMillis(), totalChars);

        EditOperation beforeStart = start.prev;
        EditOperation afterEnd = end.next;

        // Disconnect old nodes
        walker = start;
        while (walker != afterEnd) {
            EditOperation next = walker.next;
            walker.prev = null;
            walker.next = null;
            walker = next;
        }

        // Connect merged node
        merged.prev = beforeStart;
        merged.next = afterEnd;

        if (beforeStart != null)
            beforeStart.next = merged;
        else
            head = merged;

        if (afterEnd != null)
            afterEnd.prev = merged;
        else
            tail = merged;

        current = merged;
    }

    //REMOVE OLDER THAN TIMESTAMP

    public void removeOlderThan(long timestamp) {

        while (head != null && head.timestamp < timestamp) {
            EditOperation next = head.next;

            if (current == head)
                current = next;

            head.next = null;
            if (next != null)
                next.prev = null;

            head = next;
        }

        if (head == null) {
            tail = null;
            current = null;
        }
    }

    //REVERSE SEGMENT

    public void reverseHistorySegment(int startId, int endId) {

        if (head == null) return;

        EditOperation start = null;
        EditOperation end = null;

        EditOperation temp = head;
        while (temp != null) {
            if (temp.operationId == startId)
                start = temp;
            if (temp.operationId == endId)
                end = temp;
            temp = temp.next;
        }

        if (start == null || end == null)
            throw new IllegalArgumentException("IDs not found.");

        if (start == end)
            return;

        EditOperation beforeStart = start.prev;
        EditOperation afterEnd = end.next;

        EditOperation curr = start;
        EditOperation stop = afterEnd;

        while (curr != stop) {
            EditOperation next = curr.next;
            curr.next = curr.prev;
            curr.prev = next;
            curr = next;
        }

        if (beforeStart != null)
            beforeStart.next = end;
        else
            head = end;

        end.prev = beforeStart;

        if (afterEnd != null)
            afterEnd.prev = start;
        else
            tail = start;

        start.next = afterEnd;
    }

    //PRINT HISTORY

    public void printHistory() {
        EditOperation temp = head;
        while (temp != null) {
            if (temp == current)
                System.out.print(" (CURRENT) ");
            System.out.println(temp);
            temp = temp.next;
        }
        System.out.println("------------------------");
    }
}