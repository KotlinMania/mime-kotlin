import Testing
import Mime

@Suite("Mime Constants")
struct MimeConstantTests {
    @Test("Application JSON constant exposes its media type")
    func applicationJsonConstant() {
        let mime = APPLICATION_JSON
        #expect(mime.type().asStr() == "application")
        #expect(mime.subtype().asStr() == "json")
        #expect(mime.asStr() == "application/json")
        #expect(mime.essenceStr() == "application/json")
        #expect(mime.toString() == "application/json")
        #expect(mime.suffix() == nil)
    }
}
