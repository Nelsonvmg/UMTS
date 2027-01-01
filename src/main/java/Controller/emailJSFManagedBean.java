package Controller;

import javax.inject.Named;
import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.component.UIInput;
import javax.faces.context.FacesContext;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.primefaces.model.file.UploadedFile;
import java.io.*;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMultipart;
import org.primefaces.event.FileUploadEvent;
import javax.activation.DataSource;
import javax.activation.DataHandler;
import javax.mail.util.ByteArrayDataSource;
import javax.faces.view.ViewScoped;
import java.io.Serializable;

// Definición del bean gestionado por JSF con ámbito de solicitud
@Named(value = "emailJSFManagedBean")
@ViewScoped
public class emailJSFManagedBean implements Serializable {

    // Constantes y variables para configuración del correo y datos del formulario
    private static final String DEFAULT_SMTP = System.getenv().getOrDefault("SMTP_HOST", "smtp-mail.outlook.com");
    private static final int DEFAULT_PORT = Integer.parseInt(System.getenv().getOrDefault("SMTP_PORT", "587"));
    private static final String DEFAULT_USERNAME = System.getenv().getOrDefault("SMTP_USERNAME", "");
    private static final String DEFAULT_PASSWORD = System.getenv().getOrDefault("SMTP_PASSWORD", "");
    private static final Logger LOGGER = Logger.getLogger(emailJSFManagedBean.class.getName());
    private String to;
    private String from;
    private String subject;
    private String descr = "Escribe el mensaje";

    private String smtp = DEFAULT_SMTP;
    private int port = DEFAULT_PORT;
    private String username = DEFAULT_USERNAME;
    private String password = DEFAULT_PASSWORD;
    private UploadedFile uploadedFile;

    // Constructor del bean
    public emailJSFManagedBean() {
        this.smtp = DEFAULT_SMTP;
        this.port = DEFAULT_PORT;
        this.username = DEFAULT_USERNAME;
        this.password = DEFAULT_PASSWORD;
        LOGGER.info("Inicializando emailJSFManagedBean.");
    }

    // Métodos getter y setter para los campos del formulario
    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescr() {
        return descr;
    }

    public void setDescr(String descr) {
        this.descr = descr;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSmtp() {
        return smtp;
    }

    public void setSmtp(String smtp) {
        this.smtp = smtp;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public UploadedFile getUploadedFile() {
        return uploadedFile;
    }

    public void setUploadedFile(UploadedFile uploadedFile) {
        this.uploadedFile = uploadedFile;
    }

    // Método para validar la dirección de correo electrónico
    public void validateEmail(FacesContext context, UIComponent toValidate, Object value) {
        LOGGER.info("Validando dirección de correo electrónico.");
        String email = (String) value;
        if (email == null || email.isEmpty()) {
            LOGGER.warning("Email está vacío.");
            addErrorMessage(context, toValidate, "Email Requerido");
        } else if (!email.contains("@") || !email.contains(".")) {
            LOGGER.warning("Formato de Email es inválido.");
            addErrorMessage(context, toValidate, "Email Inválido");
        }
    }

    // Método para enviar el correo electrónico
    public void submitEmail() {
        LOGGER.info("Enviando email...");
        try {
            // Configuración de la sesión de correo
            Session session = createEmailSession();
            // Construcción del mensaje de correo
            Message message = constructEmailMessage(session);
            // Conexión y envío del correo
            Transport transport = session.getTransport("smtp");
            transport.connect(this.smtp, this.port, this.username, this.password);
            if (!transport.isConnected()) {
                LOGGER.severe("Fallo al conectar con el servidor SMTP.");
                FacesMessage messageError = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Fallo al conectar con el servidor SMTP.");
                FacesContext.getCurrentInstance().addMessage(null, messageError);

            }
            transport.sendMessage(message, message.getAllRecipients());
            transport.close();
            // Mensaje de éxito
            FacesMessage successMessage = new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "El correo se ha enviado correctamente");
            FacesContext.getCurrentInstance().addMessage(null, successMessage);
        } catch (MessagingException me) {
            // Manejo de errores relacionados con el envío de correo
            LOGGER.log(Level.SEVERE, "Error al enviar el email.", me);
            FacesMessage errorMessage = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo enviar el correo");
            FacesContext.getCurrentInstance().addMessage(null, errorMessage);

        } catch (IOException ex) {
            // Manejo de errores de entrada/salida
            Logger.getLogger(emailJSFManagedBean.class.getName()).log(Level.SEVERE, null, ex);
        }
        LOGGER.info("Email enviado exitosamente.");

    }

    // Método para crear la sesión de correo
    private Session createEmailSession() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", smtp);
        props.put("mail.smtp.port", port);
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.socketFactory.fallback", "true");
        return Session.getInstance(props, new javax.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    // Método para construir el mensaje de correo
    private Message constructEmailMessage(Session session) throws MessagingException, IOException {
        LOGGER.info("Inicio de la construcción del mensaje de correo electrónico.");

        MimeMessage message = new MimeMessage(session);
        LOGGER.info("MimeMessage creado.");

        message.setSubject(getSubject());
        LOGGER.info("Asunto establecido: " + getSubject());

        message.setFrom(new InternetAddress(getFrom()));
        LOGGER.info("Remitente establecido: " + getFrom());

        String[] correos_destinos = getTo().split(";");
        Address[] receptores = new Address[correos_destinos.length];
        LOGGER.info("Preparando para enviar a " + correos_destinos.length + " destinatarios.");
        for (int j = 0; j < correos_destinos.length; j++) {
            receptores[j] = new InternetAddress(correos_destinos[j]);
            LOGGER.info("Destinatario agregado: " + correos_destinos[j]);
        }
        message.setRecipients(Message.RecipientType.BCC, receptores);
        LOGGER.info("Todos los destinatarios han sido establecidos.");

        MimeBodyPart textBodyPart = new MimeBodyPart();
        textBodyPart.setText(getDescr());
        LOGGER.info("Parte del cuerpo del mensaje de texto establecida.");

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textBodyPart);
        LOGGER.info("Parte del cuerpo del mensaje añadida al multipart.");

        if (uploadedFile != null && uploadedFile.getSize() > 0) {
            LOGGER.info("Un archivo ha sido cargado y será adjuntado.");
            MimeBodyPart attachmentPart = new MimeBodyPart();
            DataSource source = new ByteArrayDataSource(uploadedFile.getContent(), uploadedFile.getContentType());
            attachmentPart.setDataHandler(new DataHandler(source));
            attachmentPart.setFileName(uploadedFile.getFileName());
            multipart.addBodyPart(attachmentPart);
            LOGGER.info("Archivo adjunto añadido al multipart: " + uploadedFile.getFileName());
        } else {
            LOGGER.info("No hay archivo para adjuntar.");
        }

        message.setContent(multipart);
        LOGGER.info("Multipart establecido como contenido del mensaje.");

        return message;
    }

    // Método para agregar un mensaje de error
    private void addErrorMessage(FacesContext context, UIComponent toValidate, String messageText) {
        LOGGER.info("Agregando mensaje de error: " + messageText);
        ((UIInput) toValidate).setValid(false);
        FacesMessage message = new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", messageText);
        context.addMessage(toValidate.getClientId(context), message);
    }

    private String uploadedFileName;

// Método para manejar la carga de archivos
    public void handleFileUpload(FileUploadEvent event) {
        LOGGER.info("Inicio de la carga del archivo.");

        UploadedFile file = event.getFile();
        if (file != null) {
            uploadedFile = file; // Guarda el archivo subido
            LOGGER.info("Archivo recibido: " + file.getFileName() + " de tamaño: " + file.getSize());

            uploadedFileName = file.getFileName(); // Guarda el nombre del archivo subido
            LOGGER.info("Nombre del archivo establecido: " + uploadedFileName);

            FacesMessage message = new FacesMessage("Éxito", uploadedFileName + " se ha cargado correctamente.");
            FacesContext.getCurrentInstance().addMessage(null, message);
            LOGGER.info("Mensaje de éxito añadido al contexto de Faces.");
        } else {
            LOGGER.warning("No se recibió ningún archivo en la carga.");
        }
    }

// Getter para uploadedFileName
    public String getUploadedFileName() {
        LOGGER.info("Obteniendo el nombre del archivo cargado: " + uploadedFileName);
        return uploadedFileName;
    }

// Setter para uploadedFileName
    public void setUploadedFileName(String uploadedFileName) {
        LOGGER.info("Estableciendo el nombre del archivo cargado: " + uploadedFileName);
        this.uploadedFileName = uploadedFileName;
    }

}
