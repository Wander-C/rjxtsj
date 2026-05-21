import java.util.*;

public class FileSystem {
    private final Node root;

    public FileSystem() {
        this.root = new Directory("/");
    }

    // 节点抽象类
    private abstract static class Node {
        protected String name;

        public Node(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public abstract int getSize();
        public abstract boolean isDirectory();
    }

    // 文件节点
    private static class File extends Node {
        private int size;

        public File(String name, int size) {
            super(name);
            this.size = Math.max(0, size); // 确保大小非负
        }

        @Override
        public int getSize() {
            return size;
        }

        @Override
        public boolean isDirectory() {
            return false;
        }

        public void setSize(int size) {
            this.size = Math.max(0, size);
        }
    }

    // 目录节点
    private static class Directory extends Node {
        private final Map<String, Node> children;

        public Directory(String name) {
            super(name);
            this.children = new TreeMap<>();
        }

        @Override
        public int getSize() {
            int total = 0;
            for (Node child : children.values()) {
                total += child.getSize();
            }
            return total;
        }

        @Override
        public boolean isDirectory() {
            return true;
        }

        public Node getChild(String name) {
            return children.get(name);
        }

        public void putChild(String name, Node node) {
            children.put(name, node);
        }

        public Collection<Node> getChildren() {
            return children.values();
        }

        public boolean hasChild(String name) {
            return children.containsKey(name);
        }

        public void removeChild(String name) {
            children.remove(name);
        }
    }

    // 验证路径是否合法（迭代一规则）
    private boolean isValidPath(String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }

        if (path.equals("/")) {
            return true;
        }

        if (path.endsWith("/")) {
            return false;
        }

        if (path.contains("//")) {
            return false;
        }

        String[] parts = path.split("/");
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (part.equals(".") || part.equals("..")) {
                return false;
            }
        }

        return true;
    }

    // 解析路径，返回父目录和最后一段名称
    private NodeAndName resolveParent(String path) {
        if (!isValidPath(path)) {
            return null;
        }

        if (path.equals("/")) {
            return new NodeAndName(null, null);
        }

        int lastSlash = path.lastIndexOf('/');
        String parentPath = lastSlash == 0 ? "/" : path.substring(0, lastSlash);
        String name = path.substring(lastSlash + 1);

        Node parent = getNode(parentPath);
        if (parent == null || !parent.isDirectory()) {
            return null;
        }

        return new NodeAndName((Directory) parent, name);
    }

    // 获取指定路径的节点
    private Node getNode(String path) {
        if (!isValidPath(path)) {
            return null;
        }

        if (path.equals("/")) {
            return root;
        }

        String[] parts = path.split("/");
        Node current = root;

        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (current.isDirectory()) {
                current = ((Directory) current).getChild(part);
                if (current == null) {
                    return null;
                }
            } else {
                return null;
            }
        }

        return current;
    }

    // MKDIR命令
    public void mkdir(String path) {
        if (!isValidPath(path) || path.equals("/")) {
            return;
        }

        NodeAndName result = resolveParent(path);
        if (result == null || result.parent == null) {
            return;
        }

        Node existing = result.parent.getChild(result.name);
        if (existing != null && existing.isDirectory()) {
            return;
        }

        result.parent.putChild(result.name, new Directory(result.name));
    }

    // TOUCH命令 - 修改：确保大小非负
    public void touch(String path, int size) {
        // 确保大小不为负数
        int validSize = Math.max(0, size);

        if (!isValidPath(path) || path.equals("/")) {
            return;
        }

        NodeAndName result = resolveParent(path);
        if (result == null || result.parent == null) {
            return;
        }

        result.parent.putChild(result.name, new File(result.name, validSize));
    }

    // LS命令
    public String ls(String path) {
        Node node = getNode(path);
        if (node == null) {
            return null;
        }

        if (!node.isDirectory()) {
            return node.getName();
        }

        Directory dir = (Directory) node;
        List<String> names = new ArrayList<>();
        for (Node child : dir.getChildren()) {
            names.add(child.getName());
        }

        if (names.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(names.get(i));
        }
        return sb.toString();
    }

    // INFO命令
    public String info(String path) {
        Node node = getNode(path);
        if (node == null) {
            return null;
        }

        return String.valueOf(node.getSize());
    }

    // 辅助类：存储父目录和节点名
    private static class NodeAndName {
        Directory parent;
        String name;

        NodeAndName(Directory parent, String name) {
            this.parent = parent;
            this.name = name;
        }
    }
}