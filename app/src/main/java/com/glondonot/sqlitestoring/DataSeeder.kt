package com.glondonot.sqlitestoring

import android.content.Context

/**
 * Clase de utilidad para insertar datos de prueba en la base de datos
 * Útil para testing y demostración de la aplicación
 */
object DataSeeder {

    /**
     * Inserta empresas de prueba en la base de datos
     * Solo insertar si la BD está vacía
     */
    fun seedDatabase(context: Context) {
        val dbHelper = DatabaseHelper(context)
        
        // Solo insertar si no hay datos
        if (dbHelper.getEmpresasCount() > 0) {
            return
        }

        val empresasPrueba = listOf(
            Empresa(
                nombre = "TechSolutions Colombia",
                url = "https://techsolutions.co",
                telefono = "+57 1 234 5678",
                email = "contacto@techsolutions.co",
                productos = "Desarrollo de aplicaciones móviles, consultoría en transformación digital, soluciones cloud",
                clasificacion = "Consultoría"
            ),
            Empresa(
                nombre = "CodeFactory S.A.S",
                url = "https://codefactory.com.co",
                telefono = "+57 300 123 4567",
                email = "info@codefactory.com.co",
                productos = "Desarrollo de software a medida, aplicaciones empresariales, ERP personalizado",
                clasificacion = "Desarrollo a la medida"
            ),
            Empresa(
                nombre = "SoftwareLab",
                url = "https://softwarelab.co",
                telefono = "+57 1 987 6543",
                email = "ventas@softwarelab.co",
                productos = "Fábrica de software nearshore, desarrollo de equipos dedicados, QA automation",
                clasificacion = "Fábrica de software"
            ),
            Empresa(
                nombre = "Digital Consulting Group",
                url = "https://digitalconsulting.com",
                telefono = "+57 320 456 7890",
                email = "contact@digitalconsulting.com",
                productos = "Arquitectura de software, auditoría tecnológica, gestión de proyectos TI",
                clasificacion = "Consultoría"
            ),
            Empresa(
                nombre = "AppMakers Colombia",
                url = "https://appmakers.co",
                telefono = "+57 1 555 1234",
                email = "hello@appmakers.co",
                productos = "Aplicaciones móviles iOS/Android, PWA, diseño UX/UI",
                clasificacion = "Desarrollo a la medida"
            ),
            Empresa(
                nombre = "GlobalSoft Factory",
                url = "https://globalsoft.com.co",
                telefono = "+57 310 789 0123",
                email = "info@globalsoft.com.co",
                productos = "Outsourcing de desarrollo, equipos nearshore, mantenimiento de software",
                clasificacion = "Fábrica de software"
            ),
            Empresa(
                nombre = "InnovateTech",
                url = "https://innovatetech.co",
                telefono = "+57 1 333 4444",
                email = "contacto@innovatetech.co",
                productos = "IA y Machine Learning, automatización de procesos, chatbots inteligentes",
                clasificacion = "Desarrollo a la medida"
            ),
            Empresa(
                nombre = "Strategic IT Advisors",
                url = "https://strategicit.com",
                telefono = "+57 315 222 3333",
                email = "advisors@strategicit.com",
                productos = "Consultoría estratégica, gobierno de TI, gestión de riesgos tecnológicos",
                clasificacion = "Consultoría"
            ),
            Empresa(
                nombre = "WebDev Solutions",
                url = "https://webdevsolutions.co",
                telefono = "+57 1 666 7777",
                email = "sales@webdevsolutions.co",
                productos = "Desarrollo web full-stack, e-commerce, portales corporativos",
                clasificacion = "Desarrollo a la medida"
            ),
            Empresa(
                nombre = "CloudTech Factory",
                url = "https://cloudtechfactory.com",
                telefono = "+57 301 444 5555",
                email = "contact@cloudtechfactory.com",
                productos = "Desarrollo en la nube, microservicios, DevOps, CI/CD",
                clasificacion = "Fábrica de software"
            )
        )

        // Insertar cada empresa
        empresasPrueba.forEach { empresa ->
            dbHelper.insertEmpresa(empresa)
        }
    }
}
