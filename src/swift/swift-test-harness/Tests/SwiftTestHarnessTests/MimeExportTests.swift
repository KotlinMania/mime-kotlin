import Testing
import Mime

@Suite("Mime Export Tests")
struct MimeExportTests {
    @Test("Parse application JSON and expose its type, subtype, and text")
    func parseApplicationJson() {
        let mime = parse(s: "application/json")
        #expect(mime.type().asStr() == "application")
        #expect(mime.subtype().asStr() == "json")
        #expect(mime.asStr() == "application/json")
        #expect(mime.essenceStr() == "application/json")
        #expect(mime.toString() == "application/json")
        #expect(mime.equals(other: APPLICATION_JSON))
    }

    @Test("Comparable MIME values preserve lexical ordering")
    func mimeOrdering() {
        let json = parse(s: "application/json")
        let plain = parse(s: "text/plain")
        #expect(json < plain)
        #expect(json <= APPLICATION_JSON)
        #expect(plain > json)
        #expect(plain >= TEXT_PLAIN)
    }
}
