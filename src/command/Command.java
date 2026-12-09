package command;

import model.RegistrationResult;

/**
 * Command pattern: encapsulates a registration request as an object.
 * The controller invokes execute() without knowing any registration logic.
 */
public interface Command {
    RegistrationResult execute();
}
