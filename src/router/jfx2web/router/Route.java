package jfx2web.router;

/** An address of the page: its query, as {@code ?sample=charts/bar/chart}. Two routes are equal when their queries are. */
public record Route(String query) {
    public static final Route HOME = new Route("");

    public static Route of(String name, String value) { return new Route("?" + name + "=" + Browser.encode(value)); }

    /** The value of a name in the query; null where there is none. */
    public String get(String name) { return Browser.parameter(query, name); }

    /** For a link. The home page is the address without a query. */
    public String href() { return query.isEmpty() ? "./" : query; }
}
