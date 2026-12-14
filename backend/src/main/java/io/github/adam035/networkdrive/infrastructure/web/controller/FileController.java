package io.github.adam035.networkdrive.infrastructure.web.controller;

import io.github.adam035.networkdrive.application.usecase.DownloadFileUseCase;
import io.github.adam035.networkdrive.application.usecase.UploadFileUseCase;
import io.github.adam035.networkdrive.application.dto.FileUploadCommand;
import io.github.adam035.networkdrive.application.dto.CommitFileChunksCommand;
import io.github.adam035.networkdrive.application.dto.UploadChunkResult;
import io.github.adam035.networkdrive.domain.model.File;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/files")
public class FileController {

    private final UploadFileUseCase uploadFileUseCase;

    private final DownloadFileUseCase downloadFileUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public File uploadFile(@RequestBody FileUploadCommand fileUploadCommand) {
        return uploadFileUseCase.uploadFile(fileUploadCommand);
    }

    @GetMapping(value = "/{fileId}/chunks/{index}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public byte[] downloadFileChunk(
            @PathVariable String fileId,
            @PathVariable long index,
            @RequestParam Long revision
    ) {
        return downloadFileUseCase.downloadFileChunk(fileId, index, revision);
    }

    @PostMapping(value = "/{fileId}/chunks/{index}", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public UploadChunkResult uploadFileChunk(
            @PathVariable String fileId,
            @PathVariable long index,
            @RequestBody byte[] encryptedChunk
    ) {
        return new UploadChunkResult(uploadFileUseCase.uploadChunk(fileId, index, encryptedChunk));
    }

    @PostMapping("/{fileId}/chunks/commit")
    public File commitFileChunks(
            @PathVariable String fileId,
            @RequestBody CommitFileChunksCommand command
    ) {
        return uploadFileUseCase.commitChunks(fileId, command);
    }

}
