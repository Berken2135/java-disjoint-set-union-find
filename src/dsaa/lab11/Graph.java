// Graph.java
package dsaa.lab11;

import java.util.HashMap; // HashMap sınıfını içe aktarır
import java.util.LinkedList; // Kuyruk ve sonuç listeleri için kullanılır
import java.util.Map; // Map interface'i için
import java.util.Map.Entry; // Map içerisindeki Entry sınıfı için
import java.util.Queue; // Kuyruk yapısı için
import java.util.SortedMap; // Sıralı map yapısı (TreeMap gibi)


public class Graph {
    int arr[][]; // Komşuluk matrisi: arr[i][j] != 0 ise i'den j'ye bağlantı vardır ve ağırlığı arr[i][j]'dir
    HashMap<String, Integer> name2Int; // Belge adlarını sayısal index'e çeviren tablo
    @SuppressWarnings("unchecked")
    Entry<String, Document>[] arrDoc = (Entry<String, Document>[]) new Map.Entry[0]; // index -> belge eşlemesi

    // Constructor - internet (isim -> Document) haritasından graph yapısı oluşturur
    public Graph(SortedMap<String, Document> internet) {
        int size = internet.size(); // toplam düğüm sayısı
        arr = new int[size][size]; // komşuluk matrisini oluştur
        name2Int = new HashMap<String, Integer>(); // isim -> index map'i

        @SuppressWarnings("unchecked") // Java generic array oluşturma uyarısını bastır
        Entry<String, Document>[] temp = (Entry<String, Document>[]) new Entry[size]; // temp array
        arrDoc = temp; // atama

        int idx = 0; // index sayacı
        for (Entry<String, Document> e : internet.entrySet()) { // her belge için
            name2Int.put(e.getKey(), idx); // belge adını index'e eşleştir
            arrDoc[idx] = e; // belgeyi dizide sakla
            idx++; // index arttır
        }

        for (int i = 0; i < size; i++) { // her belge için
            Document doc = arrDoc[i].getValue(); // belgeyi al
            for (Link l : doc.link.values()) { // belgede yer alan bağlantılar
                Integer j = name2Int.get(l.ref); // bağlantının hedef belgesinin index'i
                if (j != null) { // eğer belge mevcutsa
                    arr[i][j] = l.weight; // komşuluk matrisine ağırlığı yaz
                }
            }
        }
    }

    // Breadth-first search algoritması (Genişlik öncelikli arama)
    public String bfs(String start) {
        Integer s = name2Int.get(start); // başlangıç belgesinin index'i
        if (s == null)
            return null; // belge bulunamazsa null döndür

        int n = arr.length; // toplam düğüm sayısı
        boolean[] visited = new boolean[n]; // ziyaret edilen düğümler
        Queue<Integer> q = new LinkedList<>(); // BFS kuyruğu
        StringBuilder sb = new StringBuilder(); // çıktı için
        visited[s] = true; // başlangıç düğümünü işaretle
        q.offer(s); // kuyruğa ekle

        boolean first = true; // virgül kontrolü için
        while (!q.isEmpty()) { // kuyruk boş değilken
            int u = q.poll(); // sıradaki düğüm
            if (!first) {
                sb.append(", "); // araya virgül koy
            }
            sb.append(arrDoc[u].getKey()); // belge adını yaz
            first = false; // artık ilk değil
            for (int v = 0; v < n; v++) { // komşular için
                if (arr[u][v] > 0 && !visited[v]) { // bağlantı varsa ve ziyaret edilmemişse
                    visited[v] = true;
                    q.offer(v); // kuyruğa ekle
                }
            }
        }
        return sb.toString(); // BFS sırasını döndür
    }

    // Derinlik öncelikli arama algoritması (DFS)
    public String dfs(String start) {
        Integer s = name2Int.get(start); // başlangıç index'i
        if (s == null)
            return null; // bulunamazsa null
        int n = arr.length;
        boolean[] visited = new boolean[n]; // ziyaret kontrolü
        StringBuilder sb = new StringBuilder(); // çıktı için
        dfsHelper(s, visited, sb, true); // recursive yardımcısıyla başla
        return sb.toString();
    }

    // DFS için recursive yardımcı fonksiyon
    private void dfsHelper(int u, boolean[] visited, StringBuilder sb, boolean firstCall) {
        visited[u] = true; // ziyaret edildi işaretle
        if (!firstCall) {
            sb.append(", "); // virgül ekle
        }
        sb.append(arrDoc[u].getKey()); // belge adını yaz
        for (int v = 0; v < arr.length; v++) { // komşulara bak
            if (arr[u][v] > 0 && !visited[v]) { // bağlantı varsa ve ziyaret edilmemişse
                dfsHelper(v, visited, sb, false); // derinlemesine git
            }
        }
    }

    // Bağlı bileşen sayısını hesaplayan metod
    public int connectedComponents() {
        int n = arr.length;
        DisjointSetForest ds = new DisjointSetForest(n); // küme yapısı
        for (int i = 0; i < n; i++) {
            ds.makeSet(i); // her düğümü kendi kümesine al
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (arr[i][j] > 0) { // bağlantı varsa
                    ds.union(i, j); // birleşim yap
                }
            }
        }
        return ds.countSets(); // toplam küme sayısını döndür
    }

    // Dijkstra algoritması ile en kısa yollar
    public String DijkstraSSSP(String startVertexStr) {
        // Belirtilen başlangıç düğümünün index numarasını alıyoruz
        Integer s = name2Int.get(startVertexStr);
        if (s == null) {
            // Başlangıç düğümü graf içinde bulunamazsa null döndür
            return null;
        }

        int n = arr.length; // Toplam düğüm sayısını al
        final int INF = Integer.MAX_VALUE; // Sonsuz uzaklığı temsil eden sabit

        int[] dist = new int[n]; // Her düğüme olan uzaklıkları tutacak dizi
        int[] prev = new int[n]; // Her düğüme en kısa yol üzerindeki bir önceki düğüm
        boolean[] used = new boolean[n]; // Düğümlerin ziyaret edilip edilmediğini tutan dizi

        // Tüm düğümler için başlangıç değerlerini ayarla
        for (int i = 0; i < n; i++) {
            dist[i] = INF;    // Başta her düğüme olan mesafe sonsuz
            prev[i] = -1;     // Her düğüm için önceki düğüm bilinmiyor
            used[i] = false;  // Henüz hiçbir düğüm ziyaret edilmedi
        }
        dist[s] = 0; // Başlangıç düğümüne olan mesafe sıfırdır

        // Dijkstra algoritmasının ana döngüsü
        for (int iter = 0; iter < n; iter++) {
            int u = -1;           // Henüz en kısa mesafeye sahip düğüm bulunamadı
            int bestDist = INF;   // Şu anki en kısa mesafe değeri

            // Henüz ziyaret edilmemiş düğümler arasında en küçük mesafeye sahip olanı bul
            for (int i = 0; i < n; i++) {
                if (!used[i] && dist[i] < bestDist) {
                    bestDist = dist[i]; // Yeni en kısa mesafe bulundu
                    u = i;              // En kısa mesafenin indexi
                }
            }
            if (u == -1) break; // Eğer hiç düğüm seçilmemişse algoritmayı sonlandır (ulaşılabilir düğüm kalmamış demektir)

            used[u] = true; // Bu düğüm artık ziyaret edildi

            // Tüm komşular için kenar gevşetme işlemi yap
            for (int v = 0; v < n; v++) {
                if (arr[u][v] > 0 && !used[v]) { // Eğer u'dan v'ye kenar varsa ve v ziyaret edilmemişse
                    int w = arr[u][v]; // u'dan v'ye olan kenarın ağırlığını al
                    if (dist[u] + w < dist[v]) {
                        // u üzerinden v'ye gitmek daha kısa bir yol sağlıyorsa, mesafeyi güncelle
                        dist[v] = dist[u] + w;
                        prev[v] = u; // v'ye giden en kısa yol u'dan geliyor
                    }
                }
            }
        }

        StringBuilder out = new StringBuilder(); // Sonuçları yazmak için bir StringBuilder kullan

        // Her düğüm için sonucu yaz
        for (int i = 0; i < n; i++) {
            String vertexName = arrDoc[i].getKey(); // Düğüm ismini al

            if (i == s) {
                // Başlangıç düğümü için sadece kendine olan mesafe 0 yazılır
                out.append(vertexName).append("=").append(0).append("\n");
            } else if (dist[i] == INF) {
                // Eğer düğüme ulaşılamıyorsa, bunu bildir
                out.append("no path to ").append(vertexName).append("\n");
            } else {
                // Düğüm ulaşılabilir: en kısa yolu yazdır
                LinkedList<String> path = new LinkedList<>(); // En kısa yol üzerindeki düğüm isimlerini tutacak liste
                int cur = i; // Şu anki düğüm olarak i'den (hedef düğüm) başla

                while (cur != -1) { // cur -1 olana kadar, yani başlangıç düğümüne kadar geri git
                    path.addFirst(arrDoc[cur].getKey()); // Düğüm adını yolun başına ekle (önceye ekle ki yol sıralı olsun)
                    cur = prev[cur]; // cur değerini bir önceki düğüm olarak güncelle (yolu geri izliyoruz)
                }

                StringBuilder pathStr = new StringBuilder(); // yol ifadesi için

                // Yol üzerindeki düğümleri -> işareti ile birleştir
                for (int k = 0; k < path.size(); k++) { // path listesindeki tüm düğümleri sırayla ziyaret et
                    if (k > 0) pathStr.append("->");    // İlk düğümden sonraki her düğümden önce "->" işareti ekle
                    pathStr.append(path.get(k));       // k. sıradaki düğüm adını stringe ekle
                }

                // Toplam mesafeyi de ekle
                pathStr.append("=").append(dist[i]);
                // Sonuç çıktısına ekle
                out.append(pathStr).append("\n");
            }
        }
        // Tüm çıktıyı döndür
        return out.toString();
    }

}
