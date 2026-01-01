package ma.projet.restclient.entities

import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root

@Root(name = "List", strict = false)
class CompteList {
    @ElementList(inline = true, entry = "item")
    var comptes: List<Compte> = ArrayList()
}
