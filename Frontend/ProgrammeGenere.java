public class ProgrammeGenere {

    public static runtime.Node[] testArbres() {
        runtime.Node n = null;
        runtime.Node s = null;
        runtime.Node c = null;
        runtime.Node copie = null;
        runtime.Node tete = null;
        runtime.Node queue = null;
        runtime.Node res1 = null;
        runtime.Node[] temp = null;

        int etat = 0;
        boolean fini = false;
        while (!fini) {
            switch (etat) {
                case 0:
                    n = null;
                    s = runtime.symbole("hello");
                    c = runtime.cons(s, n);
                    copie = c;
                    tete = runtime.hd(copie);
                    queue = runtime.tl(copie);
                    res1 = runtime.cons(tete, queue);
                    fini = true;
                    break;
            }
        }
        return new runtime.Node[]{ res1 };
    }

    public static runtime.Node[] testLogique() {
        runtime.Node a1 = null;
        runtime.Node a2 = null;
        runtime.Node estEgal = null;
        runtime.Node faux = null;
        runtime.Node vrai = null;
        runtime.Node etRes = null;
        runtime.Node ouRes = null;
        runtime.Node[] temp = null;

        int etat = 0;
        boolean fini = false;
        while (!fini) {
            switch (etat) {
                case 0:
                    a1 = runtime.symbole("a");
                    a2 = runtime.symbole("a");
                    estEgal = runtime.eq(a1, a2);
                    faux = null;
                    vrai = runtime.not(faux);
                    etRes = runtime.and(estEgal, vrai);
                    ouRes = runtime.or(faux, etRes);
                    fini = true;
                    break;
            }
        }
        return new runtime.Node[]{ ouRes };
    }

    public static runtime.Node[] testBoucle(runtime.Node X) {
        runtime.Node acc = null;
        runtime.Node s = null;
        runtime.Node[] temp = null;

        int etat = 0;
        boolean fini = false;
        while (!fini) {
            switch (etat) {
                case 0:
                    acc = null;
                    etat = 1;
                    break;
                case 1:
                        if (X== null ){
                            etat = 2;
                            break; }
                    s = runtime.symbole("ok");
                    acc = runtime.cons(s, acc);
                    X = runtime.tl(X);
                    etat = 1;
                    break;
                case 2:
                    fini = true;
                    break;
            }
        }
        return new runtime.Node[]{ acc };
    }

    public static runtime.Node[] dupliquer(runtime.Node A) {
        runtime.Node doubleA = null;
        runtime.Node[] temp = null;

        int etat = 0;
        boolean fini = false;
        while (!fini) {
            switch (etat) {
                case 0:
                    doubleA = runtime.cons(A, A);
                    fini = true;
                    break;
            }
        }
        return new runtime.Node[]{ A, doubleA };
    }

    public static runtime.Node[] main(runtime.Node X) {
        runtime.Node r1 = null;
        runtime.Node r2 = null;
        runtime.Node r3 = null;
        runtime.Node r4_a = null;
        runtime.Node r4_b = null;
        runtime.Node[] temp = null;

        int etat = 0;
        boolean fini = false;
        while (!fini) {
            switch (etat) {
                case 0:
                    r1 = testArbres()[0];
                    r2 = testLogique()[0];
                    r3 = testBoucle(X)[0];
                    temp = dupliquer(r1);
                    r4_a = temp[0];
                    r4_b = temp[1];
                    fini = true;
                    break;
            }
        }
        return new runtime.Node[]{ r1, r2, r3, r4_a, r4_b };
    }

    public static void main(String[] args) {
        runtime.Node arg0 = (args.length > 0) ? runtime.parseArg(args[0]) : null;
        runtime.Node[] resultats = main(arg0);
        for (runtime.Node res : resultats) {
            System.out.println(runtime.prettyPrint(res));
        }
    }
}
