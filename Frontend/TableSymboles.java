import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.antlr.runtime.ANTLRFileStream;
import org.antlr.runtime.CommonTokenStream;
import org.antlr.runtime.tree.CommonTree;

public class TableSymboles {

    public CommonTree ast;
    public WhileLexer lexer;
    public WhileParser parser;
    private Map<String, InfoFonction> table = new HashMap<>();

    public TableSymboles(CommonTree ast, WhileLexer lexer, WhileParser parser){
        this.ast=ast;
        this.lexer=lexer;
        this.parser=parser;
    }
    public static class InfoFonction {
        public String nom;
        public List<String> entrees;
        public List<String> sorties;
        public Set<String> variablesLocales = new HashSet<>();
    
        public InfoFonction(String nom, List<String> entrees,  List<String> sorties) {
            this.nom = nom;
            if (entrees!=null){
                this.entrees =new ArrayList<>(entrees);
                variablesLocales.addAll(entrees);
            }
            else{
                this.entrees=new ArrayList<>();
            }
            if (sorties!=null){
                this.sorties =new ArrayList<>(sorties);
                variablesLocales.addAll(sorties);
            }
            else{
                this.sorties =new ArrayList<>();
            }

        }
        @Override
        public String toString() {
            return "Fonction " + nom
                    + "\n  Entrées : " + entrees
                    + "\n  Sorties : " + sorties
                    + "\n  Variables locales : " + variablesLocales;
        }
    }


    private void afficherNoeuds(CommonTree noeud, int profondeur) {
        if (noeud == null) return;

        int type = noeud.getType();
        String nomType = type >= 0 && type < WhileParser.tokenNames.length
                ? WhileParser.tokenNames[type]
                : "inconnu";

        String indentation = "  ".repeat(profondeur);
        System.out.println(indentation + "Token: " + noeud.getText()
                + " | Type: " + nomType + " (" + type + ")");

        for (int i = 0; i < noeud.getChildCount(); i++) {
            afficherNoeuds((CommonTree) noeud.getChild(i), profondeur + 1);
        }
    }

    public void parcourtProfondeurArbre(CommonTree arbre) {
        afficherNoeuds(arbre, 0);
    }

    public void parcourtPasse1(CommonTree arbre) {

        if (arbre == null) return;

        for (int i=0; i<arbre.getChildCount(); i++){
            CommonTree ast_function = (CommonTree) arbre.getChild(i);
            if (ast_function.getType() == WhileParser.FUNCTION){
                    String name = ast_function.getChild(0).getText();

                    if (table.containsKey(name)){
                        throw new IllegalArgumentException("Erreur sémantique L." + ast_function.getLine() + " : la fonction " + name + " est dupliquée");
                    }

                    List<String> params = parcourtParamOutput((CommonTree) ast_function.getChild(1), "PARAMS");
                    List<String> output = parcourtParamOutput((CommonTree) ast_function.getChild(3), "OUTPUT");
                    table.put(name, new InfoFonction(name, params, output));
            }
        }  
        if (!table.containsKey("main")){
            throw new IllegalArgumentException("Erreur sémantique : La fonction main est absente");
        }
    }

    public List<String> parcourtParamOutput(CommonTree arbre, String type) {
        List<String> list = new ArrayList<>();

        if ((type.equals("PARAMS") && arbre.getType() != WhileParser.INPUTS) || (type.equals("OUTPUT") && arbre.getType() != WhileParser.OUTPUTS)) {
            throw new IllegalArgumentException("Le noeud n'est pas de type " + type);
        }

        for (int i=0; i<arbre.getChildCount(); i++){
            if (list.contains(arbre.getChild(i).getText()) && type.equals("PARAMS")) {
                throw new IllegalArgumentException("Erreur sémantique L." + arbre.getLine() + " : La variable " + arbre.getChild(i).getText() + " est dupliquée en entrée dans la fonction " + arbre.getParent().getChild(0).getText());
            }
            list.add(arbre.getChild(i).getText());
        }
        return list;
    }

    public void parcourtPasse2(CommonTree arbre) {
        if (arbre == null) return;
        for (int i=0; i<arbre.getChildCount(); i++){
            CommonTree ast_function = (CommonTree) arbre.getChild(i);
            if (ast_function.getType() == WhileParser.FUNCTION){
                parcourtFonctionPasse2(table.get(ast_function.getChild(0).getText()), (CommonTree) ast_function.getChild(2));
            }
        }
    }

    public void parcourtFonctionPasse2(InfoFonction infoFonction, CommonTree noeud) {

        if (noeud == null) return;

        switch (noeud.getType()){
            case WhileParser.VARIABLE -> infoFonction.variablesLocales.add(noeud.getText()); //set ignore les doublons pas de vérif et var non déclarée vaut nil

            case WhileParser.ASSIGN -> {
                CommonTree noeudVariable = (CommonTree) noeud.getChild(0);
                CommonTree noeudExpression = (CommonTree) noeud.getChild(1);

                parcourtFonctionPasse2(infoFonction, noeudVariable);

                if (noeudExpression.getChildCount() == 1 && noeudExpression.getChild(0).getType() == WhileParser.CALL) {
                    verifierAppel(infoFonction, (CommonTree) noeudExpression.getChild(0), noeudVariable.getChildCount());
                } else {
                    if (noeudVariable.getChildCount() != noeudExpression.getChildCount()) {
                        throw new IllegalArgumentException("Erreur sémantique L." + noeud.getLine() + " : Affectation invalide dans " + infoFonction.nom + " : " + noeudVariable.getChildCount() + " variable(s) à gauche pour " + noeudExpression.getChildCount() + " expression(s) à droite.");
                    }
                    parcourtFonctionPasse2(infoFonction, noeudExpression);
                }
            }
            case WhileParser.CALL -> verifierAppel(infoFonction, noeud, 1);
            default -> {
                for (int j = 0; j < noeud.getChildCount(); j++) {
                    CommonTree ast_instruction = (CommonTree) noeud.getChild(j);
                    parcourtFonctionPasse2(infoFonction, ast_instruction);
                }
            }
        }
    }


    private void verifierAppel(InfoFonction infoFonction, CommonTree callNode, int nbSortie) {
        String nomFonction = callNode.getChild(0).getText();
        if (getTable().containsKey(nomFonction)) {
            if (nbSortie != getTable().get(nomFonction).sorties.size()) {
                throw new IllegalArgumentException("Erreur sémantique L." + callNode.getLine() + " : Le nombre de variables pour l'appel de la fonction " + nomFonction + " est incorrect, attendu : " + getTable().get(nomFonction).sorties.size() + ", reçu : " + nbSortie);
            }

            if (callNode.getChildCount() - 1 != getTable().get(nomFonction).entrees.size()) {
                throw new IllegalArgumentException("Erreur sémantique L." + callNode.getLine() + " : Le nombre d'arguments pour l'appel de la fonction " + nomFonction + " est incorrect, attendu : " + getTable().get(nomFonction).entrees.size() + ", reçu : " + (callNode.getChildCount() - 1));
            }

            for (int i = 1; i < callNode.getChildCount(); i++) {
                CommonTree argNode = (CommonTree) callNode.getChild(i);
                parcourtFonctionPasse2(infoFonction, argNode);
            }
        } else {
            throw new IllegalArgumentException("Erreur sémantique L." + callNode.getLine() + " : La fonction " + nomFonction + " n'est pas déclarée.");
        }
    }

    public void remplissageTableSymboles() {
        parcourtPasse1(ast);
        parcourtPasse2(ast);
    }


    public Map<String, InfoFonction> getTable() {
        return table;
    }



}