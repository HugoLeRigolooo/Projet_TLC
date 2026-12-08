import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class JavaGenerator {

    public static void genererFichier(List<Instruction3A> instructions, TableSymboles table, String cheminSortie) throws IOException {
        String codeJava = genererCodeJava(instructions, table);
        Files.writeString(Path.of(cheminSortie), codeJava);
    }

    public static String genererCodeJava(List<Instruction3A> instructions, TableSymboles table) {
        StringBuilder codeGlobal = new StringBuilder();
        codeGlobal.append("public class ProgrammeGenere {\n\n");

        String fonctionPrincipale = null;
        int nbParamsPrincipale = 0;

        int i = 0;
        while (i < instructions.size()) {
            Instruction3A inst = instructions.get(i);

            if ("FUNC_BEGIN".equals(inst.op)) {
                String nomFonction = inst.result;
                List<Instruction3A> corpsFonction = new ArrayList<>();
                i++;

                //Récupère le code de la fonction
                while (i < instructions.size() && !"FUNC_END".equals(instructions.get(i).op)) {
                    corpsFonction.add(instructions.get(i));
                    i++;
                }

                //Recupère les paramètre de la fontion
                List<String> parametresEntree = new ArrayList<>();
                if (table != null && table.getTable().get(nomFonction) != null) {
                    parametresEntree.addAll(table.getTable().get(nomFonction).entrees);
                }

                fonctionPrincipale = nomFonction;
                nbParamsPrincipale = parametresEntree.size();

                //Génère la focntion et l'ajoute à la variable codeGlobal
                codeGlobal.append(genererUneFonction(nomFonction, corpsFonction, parametresEntree));
            }
            i++;
        }

        // Générer le point d'entrée Java public static void main(String[] args)
        if (fonctionPrincipale != null) {
            codeGlobal.append(genererMainJava(fonctionPrincipale, nbParamsPrincipale));
        }

        codeGlobal.append("}\n");
        return codeGlobal.toString();
    }

    public static String genererUneFonction(String nomFonction, List<Instruction3A> instructions, List<String> parametresEntree){

        Map<String, Integer> mapLabels = new HashMap<>();
        Set<String> variables = new LinkedHashSet<>();
        int prochainEtat = 1;

        //Récupère toute les variable et Label de la fonction
        for (Instruction3A inst : instructions) {
            if ("LABEL".equals(inst.op)) {
                mapLabels.put(inst.result, prochainEtat++);
            } else {
        
                if (inst.result != null && !"GOTO".equals(inst.op) && !"IF_FALSE".equals(inst.op)) {
                    variables.add(inst.result);
                }

                if (inst.arg1 != null && !"SYMB".equals(inst.op) && !inst.op.equals("INT_VAL") && !"CALL".equals(inst.op)) {
                    variables.add(inst.arg1);
                }
                
                if (inst.arg2 != null && !"CALL".equals(inst.op)) {
                    variables.add(inst.arg2);
                }
            }
        }


        variables.removeAll(parametresEntree);

        StringBuilder code = new StringBuilder();

        
        List<String> paramsSignature = new ArrayList<>();
        for (String param : parametresEntree) {
            paramsSignature.add("runtime.Node " + param);
        }

        code.append("    public static runtime.Node[] ")
            .append(nomFonction)
            .append("(")
            .append(String.join(", ", paramsSignature))
            .append(") {\n");


            for (String var : variables) {
            code.append("        runtime.Node ").append(var).append(" = null;\n");
        }
        code.append("        runtime.Node[] temp = null;\n\n");

        code.append("        int etat = 0;\n");
        code.append("        boolean fini = false;\n");
        code.append("        while (!fini) {\n");
        code.append("            switch (etat) {\n");
        code.append("                case 0:\n");

        boolean blocTermine = false;
        List<String> paramsAppel = new ArrayList<>();
        List<String> valeursRetour = new ArrayList<>();
        int indexRetour = 0;

        for (Instruction3A inst : instructions) {
            switch (inst.op) {
                case "CONS":
                    code.append("                    ").append(inst.result)
                    .append(" = runtime.cons(").append(inst.arg1).append(", ").append(inst.arg2).append(");\n");
                    break;

                case "GOTO":
                    int cible = mapLabels.get(inst.result);
                    code.append("                    etat = ").append(cible).append(";\n");
                    code.append("                    break;\n");
                    blocTermine = true;
                    break;

                case "LABEL":
                    int etat = mapLabels.get(inst.result);
                    if (!blocTermine) {
                        code.append("                    etat = ").append(etat).append(";\n");
                        code.append("                    break;\n");
                    }
                    code.append("                case ").append(etat).append(":\n");
                    blocTermine = false;
                    break;

                case "IF_FALSE":
                    int etatIF = mapLabels.get(inst.result);
                    code.append("                    if (").append(inst.arg1).append("== null ){\n")
                    .append("                        etat = ").append(etatIF).append(";\n                        break; }\n");

                    break;

                case "HD":
                    code.append("                    ").append(inst.result)
                    .append(" = runtime.hd(").append(inst.arg1).append(");\n");
                    break;

                case "COPY":
                    code.append("                    ").append(inst.result).append(" = ").append(inst.arg1).append(";\n");
                    blocTermine = false;
                    break;

                case "NIL":
                    code.append("                    ").append(inst.result).append(" = null;\n");
                    blocTermine = false;
                    break;

                case "SYMB":
                    code.append("                    ").append(inst.result).append(" = runtime.symbole(\"").append(inst.arg1).append("\");\n");
                    blocTermine = false;
                    break;

                case "TL":
                    code.append("                    ").append(inst.result).append(" = runtime.tl(").append(inst.arg1).append(");\n");
                    blocTermine = false;
                    break;

                case "EQ":
                    code.append("                    ").append(inst.result).append(" = runtime.eq(").append(inst.arg1).append(", ").append(inst.arg2).append(");\n");
                    blocTermine = false;
                    break;

                case "NOT":
                    code.append("                    ").append(inst.result).append(" = runtime.not(").append(inst.arg1).append(");\n");
                    blocTermine = false;
                    break;

                case "AND":
                    code.append("                    ").append(inst.result).append(" = runtime.and(").append(inst.arg1).append(", ").append(inst.arg2).append(");\n");
                    blocTermine = false;
                    break;

                case "OR":
                    code.append("                    ").append(inst.result).append(" = runtime.or(").append(inst.arg1).append(", ").append(inst.arg2).append(");\n");
                    blocTermine = false;
                    break;

                case "PARAM":
                    paramsAppel.add(inst.arg1);
                    break;

                case "CALL":
                    String argsAppel = String.join(", ", paramsAppel);
                    paramsAppel.clear();
                    indexRetour = 0;

                    if (inst.result != null) {
                        code.append("                    ")
                            .append(inst.result).append(" = ")
                            .append(inst.arg1).append("(").append(argsAppel).append(")[0];\n");
                    } else {
                        code.append("                    temp = ")
                            .append(inst.arg1).append("(").append(argsAppel).append(");\n");
                    }
                    blocTermine = false;
                    break;

                case "POP_RET":
                    code.append("                    ")
                        .append(inst.result).append(" = temp[").append(indexRetour++).append("];\n");
                    blocTermine = false;
                    break;

                case "RETURN":
                    valeursRetour.add(inst.arg1);
                    break;

                case "NOP":
                    break;
                
                case "INT_VAL":
                    code.append("                    ").append(inst.result).append(" = runtime.parseArg(\"").append(inst.arg1).append("\");\n");
                    blocTermine = false;
                    break;

                case "DEC":
                    String cibleDec = (inst.result != null) ? inst.result : inst.arg1;
                    code.append("                    ").append(cibleDec).append(" = runtime.tl(").append(inst.arg1).append(");\n");
                    blocTermine = false;
                    break;

                default:
                    throw new IllegalArgumentException("Instruction 3 adresses non supportée : " + inst.op);
            }
                
                    
            }


            if (!blocTermine) {
                code.append("                    fini = true;\n");
                code.append("                    break;\n");
            }

            code.append("            }\n");
            code.append("        }\n");

            if (valeursRetour.isEmpty()) {
                code.append("        return new runtime.Node[0];\n");
            }
            
            else {
                code.append("        return new runtime.Node[]{ ")
                    .append(String.join(", ", valeursRetour))
                    .append(" };\n");
            }
            code.append("    }\n\n");

            return code.toString();

        }

        private static String genererMainJava(String nomFonctionPrincipale, int nbParams) {
            StringBuilder mainCode = new StringBuilder();
            mainCode.append("    public static void main(String[] args) {\n");

            List<String> argsConvertis = new ArrayList<>();
            for (int k = 0; k < nbParams; k++) {
                mainCode.append("        runtime.Node arg").append(k)
                        .append(" = (args.length > ").append(k).append(") ? runtime.parseArg(args[").append(k).append("]) : null;\n");
                argsConvertis.add("arg" + k);
            }

            mainCode.append("        runtime.Node[] resultats = ")
                    .append(nomFonctionPrincipale)
                    .append("(")
                    .append(String.join(", ", argsConvertis))
                    .append(");\n");

            mainCode.append("        for (runtime.Node res : resultats) {\n");
            mainCode.append("            System.out.println(runtime.prettyPrint(res));\n");
            mainCode.append("        }\n");
            mainCode.append("    }\n");

            return mainCode.toString();
        }
                    


            }


    
    

