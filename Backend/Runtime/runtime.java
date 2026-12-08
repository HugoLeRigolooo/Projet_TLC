

public class runtime {

        public static class Node{
            public Node nodeLeft;
            public Node nodeRight;
            
            public String val;

            public Node(Node nodeLeft, Node nodeRight ){
                this.nodeRight=nodeRight;
                this.nodeLeft=nodeLeft;
                this.val=null;
            }

            public Node(String val) {
                this.nodeRight = null;
                this.nodeLeft = null;
                this.val = val;
        }
        }
    
    public static boolean estSymbole(Node n) {
        return !estNil(n) && n.val != null && n.nodeLeft == null && n.nodeRight == null;
    }

    //nil représenté par une référence null 

    public static boolean estNil(Node n){
        return n == null;
    }

    public static Node symbole(String val) {
        return new Node(val);
    }

    public static Node hd(Node n) {
        if (n == null || estSymbole(n)){
            return null;
        }
        return n.nodeLeft;
    }

    public static Node tl(Node n) {
        if (n == null || estSymbole(n)){
            return null;}
        return n.nodeRight;
        }

   public static Node cons(Node... elements) { //Transforme les paramètres en tableau de Node
        // (cons) = nil
        if (elements.length == 0) {
            return null;
        }
        // (cons T) = T
        if (elements.length == 1) {
            return elements[0];
        }

        //(cons T1 T2 ... Tn) = (cons T1 (cons T2 ... (cons Tn-1 Tn)...)
        Node result = elements[elements.length - 1];
        for (int i = elements.length - 2; i >= 0; i--) {
            result = new Node(elements[i], result);
        }
        return result;
    }

    
    public static Node list(Node... elements) {

        if (elements.length == 0) {
            return null;
        }

        Node res = null;
        // (list T1 T2 ... Tn) = (cons T1 (cons T2 ... (cons Tn nil) ...))
        for (int i = elements.length - 1; i >= 0; i--) {
        res = cons(elements[i], res);
        }
        return res;
    }

  public static String prettyPrint(Node n) {
        return prettyPrinter.pp(n);
    }

    public static Node parseArg(String arg) {
        if (arg == null || arg.equals("nil")) {
            return null;
        }
        try {
            int n = Integer.parseInt(arg);
            Node res = null;
            for (int i = 0; i < n; i++) {
                res = cons(null, res);
            }
            return res;
        } catch (NumberFormatException e) {
            return symbole(arg);
        }
    }

    public static Node eq(Node a, Node b) {
        return estEgal(a, b) ? new Node(null, null) : null;
    }

    private static boolean estEgal(Node a, Node b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        if (estSymbole(a) && estSymbole(b)) return a.val.equals(b.val);
        if (estSymbole(a) || estSymbole(b)) return false;
        return estEgal(a.nodeLeft, b.nodeLeft) && estEgal(a.nodeRight, b.nodeRight);
    }

    public static Node not(Node a) {
        return (a == null) ? new Node(null, null) : null;
    }

    public static Node and(Node a, Node b) {
        return (a != null && b != null) ? new Node(null, null) : null;
    }

    public static Node or(Node a, Node b) {
        return (a != null || b != null) ? new Node(null, null) : null;
    }

}