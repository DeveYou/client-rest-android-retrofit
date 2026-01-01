package ma.projet.restclient.entities

import org.simpleframework.xml.Element
import org.simpleframework.xml.Root
import javax.xml.bind.annotation.XmlElement

@Root(name = "item", strict = false)
class Compte {
    @Element(name = "id")
    @XmlElement(name = "id")
    var id: Long? = null

    @Element(name = "solde")
    @XmlElement(name = "solde")
    var solde: Double = 0.0

    @Element(name = "type")
    @XmlElement(name = "type")
    var type: String = ""

    @Element(name = "dateCreation")
    @XmlElement(name = "dateCreation")
    var dateCreation: String = ""

    // Constructeur par défaut
    constructor()

    // Constructeur avec paramètres
    constructor(id: Long?, solde: Double, type: String, dateCreation: String) {
        this.id = id
        this.solde = solde
        this.type = type
        this.dateCreation = dateCreation
    }

    // Méthode toString pour le débogage
    override fun toString(): String {
        return "Compte{" +
                "id=" + id +
                ", solde=" + solde +
                ", type='" + type + '\'' +
                ", dateCreation='" + dateCreation + '\'' +
                '}'
    }
}
