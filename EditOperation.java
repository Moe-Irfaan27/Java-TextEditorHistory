package TextEditorHistory.src.editor;

public class EditOperation {

    int operationId;
    OperationType operationType;
    long timestamp;
    int charCount;

    EditOperation prev;
    EditOperation next;

    public EditOperation(int operationId,
                         OperationType operationType,
                         long timestamp,
                         int charCount) {
        this.operationId = operationId;
        this.operationType = operationType;
        this.timestamp = timestamp;
        this.charCount = charCount;
    }

    @Override
    public String toString() {
        return "[" + operationId + " | " + operationType +
                " | chars=" + charCount +
                " | time=" + timestamp + "]";
    }
}