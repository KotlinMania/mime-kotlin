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

    @Test("Params and MimeIter expose concrete Swift-safe types")
    func paramsAndMimeIter() {
        let utf8 = parse(s: "text/plain; charset=utf-8")
        let params = utf8.params()
        #expect(params.sizeHint().lower == 1)
        #expect(params.sizeHint().upper == 1)
        #expect(params.hasNext())
        let entry = params.next()
        #expect(entry.name.asStr() == "charset")
        #expect(entry.value.asStr() == "utf-8")
        #expect(!params.hasNext())

        let iter = MimeIter(sourceText: "application/json, invalid, text/plain")
        #expect(iter.hasNext())
        let first = iter.next()
        switch first.sealedType() {
        case let .ok(ok):
            #expect(ok.value.mime.asStr() == "application/json")
        case .err:
            Issue.record("Expected first item to be Ok")
        }
        let second = iter.next()
        switch second.sealedType() {
        case .ok:
            Issue.record("Expected second item to be Err")
        case let .err(err):
            #expect(err.value.slice == "invalid")
        }
        let third = iter.next()
        switch third.sealedType() {
        case let .ok(ok):
            #expect(ok.value.mime.asStr() == "text/plain")
        case .err:
            Issue.record("Expected third item to be Ok")
        }
        #expect(!iter.hasNext())
    }
}
