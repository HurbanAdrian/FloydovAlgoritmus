import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Scanner;

public class DiGraf {
    private ArrayList<Vrchol> vrcholy;
    private ArrayList<OrHrana> orHrany;
    private int[][] maticaC;
    private int[][] maticaX;
    public static final int NEKONECNO = 9999; //Integer.max_VALUE / 2 by mohlo byt tiez


    public DiGraf() {
        this.vrcholy = new ArrayList<Vrchol>();
        this.orHrany = new ArrayList<OrHrana>();

    }

    public DiGraf(int pocetVrcholov) {
        this.vrcholy = new ArrayList<Vrchol>();
        this.orHrany = new ArrayList<OrHrana>();

        for (int i = 1; i <= pocetVrcholov; i++) {
            Vrchol x = new Vrchol(i);
            this.vrcholy.add(x);

        }
    }
    public ArrayList<Vrchol> getVrcholy() {
        return vrcholy;
    }

    public ArrayList<OrHrana> getHrany() {
        return orHrany;
    }

    public void printInfo() {
        System.out.println("Pocet vrcholov: " + vrcholy.size());
        System.out.println("Pocet hran: " + orHrany.size());
    }

    public Vrchol najdiVrchol(int v) {
        return vrcholy.get(v-1);
    }

    //ked z inym grafom robit vytvoris novy subor, ako napr. graf3 teraz
    public static DiGraf nacitajSubor(String nazovSuboru) throws FileNotFoundException {
        Scanner sc = new Scanner(new FileInputStream(nazovSuboru));
        int pocetVrcholov = 1;
        int pocetHran = 0;
        //najskor len preskenovat

        while (sc.hasNext()) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int c = sc.nextInt();

            pocetHran++;
            //2 zapisy rozne ifov
            if (u > pocetVrcholov) {
                pocetVrcholov = u;
            }
            if (v > pocetVrcholov) pocetVrcholov = v;
        }
        sc.close();

        //a az potom zacat pridavat do grafu
        DiGraf g = new DiGraf(pocetVrcholov);

        sc = new Scanner(new FileInputStream(nazovSuboru));
        while (sc.hasNext()) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int c = sc.nextInt();

            OrHrana h = new OrHrana(g.najdiVrchol(u), g.najdiVrchol(v), c);
            g.orHrany.add(h);

        }
        sc.close();
        for (Vrchol vrchol : g.getVrcholy()) {
            for (OrHrana hrana : g.getHrany()) {
                if (hrana.getZac().getCisloVrcholu() == vrchol.getCisloVrcholu()) {
                    vrchol.pridajHranu(hrana);
                    //System.out.println(vrchol.getCisloVrcholu() + " ma hranu " + hrana.getKon().getCisloVrcholu());
                }
            }
        }

        return g;
    }

    public void printVrcholy() {
        System.out.print("V = {");
        boolean prvy = true;
        for (Vrchol v : this.vrcholy) {
            if (prvy) prvy = false;
            else System.out.print(",");

            System.out.print("" + v.toString());
        }
        System.out.println("}");
    }

    public void printHrany() {
        System.out.print("H = {");
        boolean prvy = true;
        for (OrHrana h : this.orHrany) {
            if (prvy) prvy = false;
            else System.out.print(",");

            System.out.print("" + h);   //malo by to automaticky ked vie ze potrebuje String
        }
        System.out.println("}");

    }

    public void floydovAlgoritmus() {       //inicializacia Floydovho algoritmu, matice
        //Inicializacia matic v zakladnom stave
        this.maticaC = new int[this.vrcholy.size()+1][this.vrcholy.size()+1];
        this.maticaX = new int[this.vrcholy.size()+1][this.vrcholy.size()+1];
        for (int i = 0; i < this.vrcholy.size(); i++) {
            for (int j = 0; j < this.vrcholy.size(); j++) {
                if (i == j) {
                    this.maticaC[i][j] = 0;
                    this.maticaX[i][j] = i;
                } else {
                    this.maticaC[i][j] = NEKONECNO;
                    this.maticaX[i][j] = NEKONECNO;
                }

            }
        }

        //priradenie hodnot do matic z ArrayListu orientovanych hran
        for (int i = 0; i < this.orHrany.size(); i++) {
            int vrcholZac = this.orHrany.get(i).getZac().getCisloVrcholu();
            int vrcholKon = this.orHrany.get(i).getKon().getCisloVrcholu();
            int cena = this.orHrany.get(i).getCena();

            this.maticaC[vrcholZac][vrcholKon] = cena;
            this.maticaX[vrcholZac][vrcholKon] = vrcholZac;
        }

        //hladanie najlepsej cesty a aktualizovanie matice
        for (int i = 0; i < this.vrcholy.size(); i++) {
            for (int j = 0; j < this.vrcholy.size(); j++) {
                if (i == j || this.maticaC[i][j] == NEKONECNO) {    //preskocime neriesime
                    continue;
                }
                for (int k = 0; k < this.vrcholy.size(); k++) {
                    if (i == k || this.maticaC[i][k] == NEKONECNO) {
                        continue;
                    }   //prienik akoby ked i je riadok a j stlpec a k to spaja
                    if (this.maticaC[j][k] > this.maticaC[j][i] + this.maticaC[i][k]) {
                        this.maticaC[j][k] = this.maticaC[j][i] + this.maticaC[i][k];
                        this.maticaX[j][k] = this.maticaX[i][k];
                    }
                }
            }
        }

    }

    public void najdiNajkratsiuCestu(int zaciatocny, int cielovy) {
        if (this.maticaC[zaciatocny][cielovy] == NEKONECNO) {       //skontrolovanie ci existuje cesta
            System.out.println("Z vrcholu " + zaciatocny + " do vrcholu " + cielovy + " sa neda dostat ziadnou cestou");
            return;
        }

        ArrayList<Integer> cesta = new ArrayList<>();       //vytvorenie zoznamu v opacnom poradi s pridavanim poslednej cesty
        cesta.add(cielovy);                                 //premenna sa postupne aktualizuje kym nedojdeme na zaciatok
        int premenna = cielovy;             //hladame
        while (this.maticaX[zaciatocny][premenna] != zaciatocny) {
            cesta.add(this.maticaX[zaciatocny][premenna]);
            premenna = this.maticaX[zaciatocny][premenna];
        }

        //do stringu ulozime postupku vypisanu z ArrayListu a vyhodime vysledok
        int ulozenaVelkostCesty = cesta.size() - 1;
        String postupka = "";
        for (int i = 0; i < cesta.size(); i++) {
            postupka = postupka + " " +cesta.get(ulozenaVelkostCesty);
            ulozenaVelkostCesty--;
        }
        System.out.println("K vrcholu " + cielovy + " sa z vrcholu " + zaciatocny + " dostanes cestou <" + postupka + "> a dlzku ma " + this.maticaC[zaciatocny][cielovy]);
    }


    public void printZnacky() {
        System.out.println("Znacky vrcholov:");
        for (Vrchol v : vrcholy) {
            System.out.println("vrchol " + v + " znacka t = " + v.getT() + " ,znacka x = " + v.getX());
        }
    }


}
