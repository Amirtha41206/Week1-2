import java.util.*;

class VideoData {
    String videoId;
    String content;

    VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }
}

class MultiLevelCacheSystem {

    private final int L1_CAPACITY = 10000;
    private final int L2_CAPACITY = 100000;

    // L1 Cache (Memory) with LRU
    private LinkedHashMap<String, VideoData> L1Cache =
            new LinkedHashMap<String, VideoData>(L1_CAPACITY, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                    return size() > L1_CAPACITY;
                }
            };

    // L2 Cache (SSD simulated)
    private LinkedHashMap<String, VideoData> L2Cache =
            new LinkedHashMap<String, VideoData>(L2_CAPACITY, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                    return size() > L2_CAPACITY;
                }
            };

    // L3 Database
    private HashMap<String, VideoData> database = new HashMap<>();

    // Access counts
    private HashMap<String, Integer> accessCount = new HashMap<>();

    // Stats
    private int l1Hits = 0, l2Hits = 0, l3Hits = 0;
    private int totalRequests = 0;

    public MultiLevelCacheSystem() {

        // simulate database videos
        for (int i = 1; i <= 200000; i++) {
            database.put("video_" + i, new VideoData("video_" + i, "VideoContent_" + i));
        }
    }

    public VideoData getVideo(String videoId) {

        totalRequests++;

        // L1 lookup
        if (L1Cache.containsKey(videoId)) {
            l1Hits++;
            System.out.println("L1 Cache HIT (0.5ms)");
            incrementAccess(videoId);
            return L1Cache.get(videoId);
        }

        System.out.println("L1 Cache MISS (0.5ms)");

        // L2 lookup
        if (L2Cache.containsKey(videoId)) {

            l2Hits++;
            System.out.println("L2 Cache HIT (5ms)");

            VideoData video = L2Cache.get(videoId);

            promoteToL1(video);

            incrementAccess(videoId);

            return video;
        }

        System.out.println("L2 Cache MISS");

        // L3 database lookup
        VideoData video = database.get(videoId);

        if (video != null) {

            l3Hits++;
            System.out.println("L3 Database HIT (150ms)");

            L2Cache.put(videoId, video);

            accessCount.put(videoId, 1);
        }

        return video;
    }

    private void promoteToL1(VideoData video) {

        int count = accessCount.getOrDefault(video.videoId, 0);

        if (count > 3) {
            L1Cache.put(video.videoId, video);
            System.out.println("Promoted to L1");
        }
    }

    private void incrementAccess(String videoId) {

        accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);
    }

    public void invalidateVideo(String videoId) {

        L1Cache.remove(videoId);
        L2Cache.remove(videoId);
        database.remove(videoId);

        System.out.println("Cache invalidated for " + videoId);
    }

    public void getStatistics() {

        double l1Rate = (l1Hits * 100.0) / totalRequests;
        double l2Rate = (l2Hits * 100.0) / totalRequests;
        double l3Rate = (l3Hits * 100.0) / totalRequests;

        System.out.println("L1: Hit Rate " + String.format("%.2f", l1Rate) + "% Avg Time: 0.5ms");
        System.out.println("L2: Hit Rate " + String.format("%.2f", l2Rate) + "% Avg Time: 5ms");
        System.out.println("L3: Hit Rate " + String.format("%.2f", l3Rate) + "% Avg Time: 150ms");

        double overall = ((l1Hits + l2Hits + l3Hits) * 100.0) / totalRequests;

        System.out.println("Overall: Hit Rate " + String.format("%.2f", overall) + "%");
    }
}

public class MultiLevelCacheDemo {

    public static void main(String[] args) {

        MultiLevelCacheSystem cache = new MultiLevelCacheSystem();

        cache.getVideo("video_123");
        cache.getVideo("video_123");
        cache.getVideo("video_999");

        cache.getStatistics();
    }
}